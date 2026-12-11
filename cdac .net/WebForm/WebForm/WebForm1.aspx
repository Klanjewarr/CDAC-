<%@ Page Language="C#" AutoEventWireup="true" CodeBehind="WebForm1.aspx.cs" Inherits="WebForm.WebForm1" %>

<!DOCTYPE html>
<html xmlns="http://www.w3.org/1999/xhtml">
<head runat="server">
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1" />
    <title>Sign Up</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet" />
    <style>
        .slider-img { height: 100%; min-height: 620px; object-fit: cover; }
        .slider-card { min-height: 620px; }
    </style>
</head>
<body class="bg-light">
    <form id="form1" runat="server">
        <div class="container py-5">
            <div class="row shadow rounded-4 bg-white overflow-hidden">

                <!-- LEFT: SIGN UP FORM -->
                <div class="col-lg-6 p-4 p-md-5">
                    <h2 class="mb-4 fw-bold">SIGN UP</h2>

                    <asp:Label ID="lblMsg" runat="server" Visible="false"></asp:Label>

                    <div class="mb-3">
                        <label class="form-label">User Name</label>
                        <asp:TextBox ID="txtUser" runat="server" CssClass="form-control"></asp:TextBox>
                    </div>

                    <div class="mb-3">
                        <label class="form-label">Email</label>
                        <div class="input-group">
                            <asp:TextBox ID="txtEmail" runat="server" CssClass="form-control" TextMode="Email"></asp:TextBox>
                            <asp:Button ID="btnVerify" runat="server" Text="Verify"
                                CssClass="btn btn-outline-primary" OnClick="btnVerify_Click" />
                        </div>
                    </div>

                    <asp:Panel ID="pnlOtp" runat="server" Visible="false" CssClass="mb-3">
                        <label class="form-label">Enter OTP sent to your email</label>
                        <div class="input-group">
                            <asp:TextBox ID="txtOtp" runat="server" CssClass="form-control" MaxLength="6"></asp:TextBox>
                            <asp:Button ID="btnConfirm" runat="server" Text="Confirm OTP"
                                CssClass="btn btn-primary" OnClick="btnConfirm_Click" />
                        </div>
                    </asp:Panel>

                    <div class="mb-3">
                        <label class="form-label">Password</label>
                        <asp:TextBox ID="txtPass" runat="server" CssClass="form-control" TextMode="Password"></asp:TextBox>
                    </div>

                    <div class="mb-3">
                        <label class="form-label">Confirm Password</label>
                        <asp:TextBox ID="txtConfirm" runat="server" CssClass="form-control" TextMode="Password"></asp:TextBox>
                    </div>

                    <div class="mb-4">
                        <label class="form-label">Image Upload</label>
                        <div class="input-group">
                            <asp:FileUpload ID="fuImage" runat="server" CssClass="form-control" AllowMultiple="true" Enabled="false" />
                            <asp:Button ID="btnUpload" runat="server" Text="Upload"
                                CssClass="btn btn-outline-primary" Enabled="false" OnClick="btnUpload_Click" />
                        </div>
                        <div class="form-text">Unlocks after email verification. Max 5 images (.jpg, .jpeg, .png, up to 2 MB each).</div>

                        <asp:Repeater ID="rptImages" runat="server">
                            <HeaderTemplate>
                                <div class="row g-2 mt-2">
                            </HeaderTemplate>
                            <ItemTemplate>
                                <div class="col-4 col-sm-3">
                                    <img src='<%# ResolveUrl("~/Uploads/" + Container.DataItem) %>'
                                         class="img-thumbnail w-100"
                                         style="height: 80px; object-fit: cover;"
                                         alt="Uploaded image" />
                                </div>
                            </ItemTemplate>
                            <FooterTemplate>
                                </div>
                            </FooterTemplate>
                        </asp:Repeater>
                    </div>

                    <asp:Button ID="btnSave" runat="server" Text="Save"
                        CssClass="btn btn-dark w-100 py-2" OnClick="btnSave_Click" />
                </div>

                <!-- RIGHT: IMAGE SLIDER -->
                <div class="col-lg-6 p-0 d-none d-lg-block">
                    <div id="mySlider" class="carousel slide h-100" data-bs-ride="carousel">
                        <asp:PlaceHolder ID="phDefaultSlider" runat="server">
                            <div class="carousel-indicators">
                                <button type="button" data-bs-target="#mySlider" data-bs-slide-to="0" class="active"></button>
                                <button type="button" data-bs-target="#mySlider" data-bs-slide-to="1"></button>
                                <button type="button" data-bs-target="#mySlider" data-bs-slide-to="2"></button>
                            </div>
                            <div class="carousel-inner h-100">
                                <div class="carousel-item active h-100">
                                    <div class="d-flex flex-column justify-content-center align-items-center text-white text-center p-5 h-100 slider-card"
                                         style="background: linear-gradient(135deg, #0d6efd 0%, #6610f2 100%);">
                                        <h3 class="fw-bold mb-3">Welcome</h3>
                                        <p class="lead mb-0">Verify your email to unlock secure image uploads.</p>
                                    </div>
                                </div>
                                <div class="carousel-item h-100">
                                    <div class="d-flex flex-column justify-content-center align-items-center text-white text-center p-5 h-100 slider-card"
                                         style="background: linear-gradient(135deg, #198754 0%, #0dcaf0 100%);">
                                        <h3 class="fw-bold mb-3">Upload Up to 5 Images</h3>
                                        <p class="lead mb-0">Supports .jpg, .jpeg, and .png files up to 2 MB each.</p>
                                    </div>
                                </div>
                                <div class="carousel-item h-100">
                                    <div class="d-flex flex-column justify-content-center align-items-center text-white text-center p-5 h-100 slider-card"
                                         style="background: linear-gradient(135deg, #212529 0%, #495057 100%);">
                                        <h3 class="fw-bold mb-3">Ready to Get Started</h3>
                                        <p class="lead mb-0">Complete your profile and save your registration.</p>
                                    </div>
                                </div>
                            </div>
                        </asp:PlaceHolder>

                        <asp:PlaceHolder ID="phUploadedSlider" runat="server" Visible="false">
                            <div class="carousel-indicators">
                                <asp:Repeater ID="rptSliderIndicators" runat="server">
                                    <ItemTemplate>
                                        <button type="button" data-bs-target="#mySlider"
                                            data-bs-slide-to='<%# Container.ItemIndex %>'
                                            class='<%# Container.ItemIndex == 0 ? "active" : "" %>'></button>
                                    </ItemTemplate>
                                </asp:Repeater>
                            </div>
                            <div class="carousel-inner h-100">
                                <asp:Repeater ID="rptSliderImages" runat="server">
                                    <ItemTemplate>
                                        <div class='<%# Container.ItemIndex == 0 ? "carousel-item active h-100" : "carousel-item h-100" %>'>
                                            <img src='<%# ResolveUrl("~/Uploads/" + Container.DataItem) %>'
                                                 class="d-block w-100 slider-img"
                                                 alt="Uploaded image" />
                                        </div>
                                    </ItemTemplate>
                                </asp:Repeater>
                            </div>
                        </asp:PlaceHolder>

                        <button class="carousel-control-prev" type="button" data-bs-target="#mySlider" data-bs-slide="prev">
                            <span class="carousel-control-prev-icon"></span>
                        </button>
                        <button class="carousel-control-next" type="button" data-bs-target="#mySlider" data-bs-slide="next">
                            <span class="carousel-control-next-icon"></span>
                        </button>
                    </div>
                </div>

            </div>
        </div>
    </form>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>