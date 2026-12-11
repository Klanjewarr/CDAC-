<%@ Page Language="C#" AutoEventWireup="true" CodeBehind="WebForm2.aspx.cs" Inherits="WebForm.WebForm2" %>

<!DOCTYPE html>
<html>
<head>
    <title>Image Slider with Upload</title>

    <style>
        body {
            font-family: Arial;
            text-align: center;
        }

        .container {
            margin: 30px auto;
            width: 600px;
        }

        .slider {
            width: 100%;
            height: 350px;
            overflow: hidden;
            border: 2px solid black;
            margin-top: 20px;
        }

        .slider img {
            width: 100%;
            height: 100%;
            object-fit: cover;
        }

        button {
            padding: 10px 20px;
            margin: 10px;
            cursor: pointer;
        }
    </style>
</head>

<body>

    <div class="container">

        <h2>Image Slider</h2>

        <form id="imageForm">
            <input type="file" id="imageInput"
                   accept="image/*" multiple required>

            <button type="submit">Add Images</button>
        </form>

        <div class="slider">
            <img id="slideImage" alt="Slider Image" style="display: none;">
            <p id="emptyText" style="line-height: 350px; margin: 0; color: #666;">No images added yet</p>
        </div>

        <button onclick="previousImage()">Previous</button>
        <button onclick="nextImage()">Next</button>

    </div>

    <script>

        let images = [];
        let currentIndex = 0;

        let form = document.getElementById("imageForm");

        form.addEventListener("submit", function(event) {

            event.preventDefault();

            let files = document.getElementById("imageInput").files;

            for(let i = 0; i < files.length; i++) {

                let imageURL = URL.createObjectURL(files[i]);

                images.push(imageURL);
            }

            currentIndex = 0;
            showImage();

            document.getElementById("imageInput").value = "";

        });

        function showImage() {

            if(images.length > 0) {
                let img = document.getElementById("slideImage");
                img.src = images[currentIndex];
                img.style.display = "block";
                document.getElementById("emptyText").style.display = "none";
            }

        }

        function nextImage() {

            if(images.length > 0) {

                currentIndex++;

                if(currentIndex == images.length) {
                    currentIndex = 0;
                }

                showImage();
            }

        }

        function previousImage() {

            if(images.length > 0) {

                currentIndex--;

                if(currentIndex < 0) {
                    currentIndex = images.length - 1;
                }

                showImage();
            }

        }

    </script>

</body>
</html>