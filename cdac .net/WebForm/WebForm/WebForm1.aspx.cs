using System;
using System.Collections.Generic;
using System.IO;
using System.Net;
using System.Net.Mail;
using System.Web;
using System.Web.Configuration;

namespace WebForm
{
    public partial class WebForm1 : System.Web.UI.Page
    {
        // Read from Web.config, so the password is not inside the code
        private string SmtpEmail { get { return WebConfigurationManager.AppSettings["SmtpEmail"]; } }
        private string SmtpAppPassword { get { return WebConfigurationManager.AppSettings["SmtpAppPassword"]; } }

        private const int MaxImages = 5;

        protected void Page_Load(object sender, EventArgs e)
        {
            if (!IsPostBack)
            {
                Session["OTP"] = null;
                Session["OTPTime"] = null;
                Session["OTPEmail"] = null;
                Session["Verified"] = false;
                Session["Images"] = new List<string>();
            }
            else
            {
                // Preserve password fields across postbacks (Verify, Confirm OTP, Upload)
                if (!string.IsNullOrEmpty(txtPass.Text))
                    txtPass.Attributes["value"] = txtPass.Text;
                if (!string.IsNullOrEmpty(txtConfirm.Text))
                    txtConfirm.Attributes["value"] = txtConfirm.Text;
            }

            // Re-apply the lock state on every load
            bool verified = IsVerified();
            fuImage.Enabled = verified;
            btnUpload.Enabled = verified;
        }

        // Runs just before the page is drawn: always show the latest images
        protected void Page_PreRender(object sender, EventArgs e)
        {
            var images = GetImages();
            rptImages.DataSource = images;
            rptImages.DataBind();

            bool hasImages = images.Count > 0;
            phDefaultSlider.Visible = !hasImages;
            phUploadedSlider.Visible = hasImages;

            if (hasImages)
            {
                rptSliderIndicators.DataSource = images;
                rptSliderIndicators.DataBind();
                rptSliderImages.DataSource = images;
                rptSliderImages.DataBind();
            }
        }

        private bool IsVerified()
        {
            return Session["Verified"] is bool v && v;
        }

        private List<string> GetImages()
        {
            var list = Session["Images"] as List<string>;
            if (list == null)
            {
                list = new List<string>();
                Session["Images"] = list;
            }
            return list;
        }

        // 1) VERIFY
        protected void btnVerify_Click(object sender, EventArgs e)
        {
            string email = txtEmail.Text.Trim();
            if (email == "")
            {
                ShowMsg("Please enter your email first.", "warning");
                return;
            }

            if (string.IsNullOrWhiteSpace(SmtpEmail) ||
                string.IsNullOrWhiteSpace(SmtpAppPassword) ||
                SmtpAppPassword == "YOUR-NEW-APP-PASSWORD")
            {
                ShowMsg("SMTP is not configured. Set a valid Gmail App Password for SmtpAppPassword in Web.config.", "danger");
                return;
            }

            string otp = new Random().Next(100000, 1000000).ToString();
            Session["OTP"] = otp;
            Session["OTPTime"] = DateTime.Now;
            Session["OTPEmail"] = email;

            try
            {
                SendOtpEmail(email, otp);
                pnlOtp.Visible = true;
                ShowMsg("OTP sent to " + email + ". Valid for 5 minutes.", "info");
            }
            catch (Exception ex)
            {
                string reason = ex.InnerException != null ? ex.InnerException.Message : ex.Message;
                ShowMsg("Could not send email: " + reason, "danger");
            }
        }

        // 2) CONFIRM OTP
        protected void btnConfirm_Click(object sender, EventArgs e)
        {
            string savedOtp = Session["OTP"] as string;
            DateTime? sentAt = Session["OTPTime"] as DateTime?;
            string otpEmail = Session["OTPEmail"] as string;

            if (savedOtp == null || sentAt == null || otpEmail == null)
            {
                ShowMsg("Click Verify first to get an OTP.", "warning");
                return;
            }

            if (!string.Equals(txtEmail.Text.Trim(), otpEmail, StringComparison.OrdinalIgnoreCase))
            {
                ShowMsg("Email changed after requesting OTP. Click Verify again.", "warning");
                return;
            }

            if ((DateTime.Now - sentAt.Value).TotalMinutes > 5)
            {
                ShowMsg("OTP expired. Click Verify again.", "danger");
                return;
            }

            if (txtOtp.Text.Trim() == savedOtp)
            {
                Session["Verified"] = true;
                Session["OTP"] = null;
                Session["OTPTime"] = null;
                Session["OTPEmail"] = null;

                btnVerify.Text = "✔ Verified";
                btnVerify.CssClass = "btn btn-success";
                btnVerify.Enabled = false;

                txtEmail.ReadOnly = true;
                pnlOtp.Visible = false;
                fuImage.Enabled = true;
                btnUpload.Enabled = true;

                ShowMsg("Email verified! You can now upload images.", "success");
            }
            else
            {
                ShowMsg("Wrong OTP. Try again.", "danger");
            }
        }

        // 3) UPLOAD (one or many images)
        protected void btnUpload_Click(object sender, EventArgs e)
        {
            if (!IsVerified())
            {
                ShowMsg("Please verify your email first.", "danger");
                return;
            }

            if (!fuImage.HasFiles)
            {
                ShowMsg("Please choose at least one image.", "warning");
                return;
            }

            var saved = GetImages();
            string folder = Server.MapPath("~/Uploads/");
            if (!Directory.Exists(folder)) Directory.CreateDirectory(folder);

            int ok = 0, skipped = 0;

            foreach (HttpPostedFile file in fuImage.PostedFiles)
            {
                if (file.ContentLength == 0) continue;

                if (saved.Count >= MaxImages) { skipped++; continue; }

                string ext = Path.GetExtension(file.FileName).ToLower();
                bool okType = ext == ".jpg" || ext == ".jpeg" || ext == ".png";
                bool okSize = file.ContentLength <= 2 * 1024 * 1024;

                if (!okType || !okSize) { skipped++; continue; }

                string newName = Guid.NewGuid() + ext;
                file.SaveAs(Path.Combine(folder, newName));
                saved.Add(newName);
                ok++;
            }

            string msg = ok + " image(s) uploaded.";
            if (skipped > 0)
                msg += " " + skipped + " skipped (wrong type, over 2 MB, or limit of " + MaxImages + " reached).";

            ShowMsg(msg, ok > 0 ? "success" : "warning");
        }

        // 4) SAVE
        protected void btnSave_Click(object sender, EventArgs e)
        {
            if (!IsVerified())
            {
                ShowMsg("Please verify your email first.", "danger");
                return;
            }

            if (txtUser.Text.Trim() == "" || txtPass.Text == "")
            {
                ShowMsg("User name and password are required.", "warning");
                return;
            }

            if (txtPass.Text != txtConfirm.Text)
            {
                ShowMsg("Passwords do not match.", "danger");
                return;
            }

            if (GetImages().Count == 0)
            {
                ShowMsg("Please upload at least one image.", "warning");
                return;
            }

            // TODO: save user + GetImages() names to database (hash the password first!)
            ShowMsg("Sign up successful!", "success");
        }

        private void SendOtpEmail(string toEmail, string otp)
        {
            using (var mail = new MailMessage())
            {
                mail.From = new MailAddress(SmtpEmail, "My App");
                mail.To.Add(toEmail);
                mail.Subject = "Your OTP code";
                mail.Body = "Your OTP is " + otp + ". It is valid for 5 minutes.";

                using (var smtp = new SmtpClient("smtp.gmail.com", 587))
                {
                    smtp.EnableSsl = true;
                    smtp.Credentials = new NetworkCredential(SmtpEmail, SmtpAppPassword);
                    smtp.Send(mail);
                }
            }
        }

        private void ShowMsg(string text, string type)
        {
            lblMsg.Text = text;
            lblMsg.CssClass = "alert alert-" + type + " d-block";
            lblMsg.Visible = true;
        }
    }
}