
const imageInput = document.getElementById("imageInput");
const imagePreview = document.getElementById("imagePreview");
const analyzeButton = document.getElementById("analyzeButton");
const removeButton = document.getElementById("removeButton");
const message = document.getElementById("message");

const resultSection = document.getElementById("resultSection");
const promptText = document.getElementById("promptText");
const copyButton = document.getElementById("copyButton");

let selectedFile = null;
let imageURL = null;


// Handle image selection
function handleImage(file) {

    if (!file) return;

    const allowedTypes = [
        "image/png",
        "image/jpeg",
        "image/webp"
    ];

    if (!allowedTypes.includes(file.type)) {
        message.textContent = "Please upload PNG, JPG, or WebP.";
        return;
    }

    if (file.size > 10 * 1024 * 1024) {
        message.textContent = "Image size must not exceed 10 MB.";
        return;
    }

    if (imageURL) {
        URL.revokeObjectURL(imageURL);
    }

    selectedFile = file;
    imageURL = URL.createObjectURL(file);

    imagePreview.innerHTML = "";

    const image = document.createElement("img");
    image.src = imageURL;
    image.alt = "Uploaded image preview";

    imagePreview.appendChild(image);

    message.textContent = "Image uploaded successfully!";

    analyzeButton.disabled = false;
    removeButton.disabled = false;

    resultSection.hidden = true;
    promptText.textContent = "";
    copyButton.textContent = "Copy prompt";
}


// Remove selected image
function removeImage() {

    if (imageURL) {
        URL.revokeObjectURL(imageURL);
        imageURL = null;
    }

    selectedFile = null;
    imageInput.value = "";

    imagePreview.innerHTML = `
        <div class="preview-placeholder">
            <span class="placeholder-symbol">＋</span>
            <p>Your image preview will appear here</p>
            <span>Drag an image into this area</span>
        </div>
    `;

    message.textContent = "";

    analyzeButton.disabled = true;
    removeButton.disabled = true;

    resultSection.hidden = true;
    promptText.textContent = "";
}


// File selection
imageInput.addEventListener("change", function () {
    handleImage(imageInput.files[0]);
});


// Drag and drop
imagePreview.addEventListener("dragover", function (event) {
    event.preventDefault();
    imagePreview.classList.add("drag-over");
});

imagePreview.addEventListener("dragleave", function () {
    imagePreview.classList.remove("drag-over");
});

imagePreview.addEventListener("drop", function (event) {
    event.preventDefault();

    imagePreview.classList.remove("drag-over");

    const file = event.dataTransfer.files[0];

    handleImage(file);
});


// Remove image button
removeButton.addEventListener("click", removeImage);


// Analyze image and generate prompt
analyzeButton.addEventListener("click", async function () {

    if (!selectedFile) {
        message.textContent = "Please upload an image first.";
        return;
    }

    const formData = new FormData();
    formData.append("image", selectedFile);

    try {

        analyzeButton.disabled = true;
        removeButton.disabled = true;

        resultSection.hidden = true;

        message.textContent = "Analyzing image... Please wait.";

        const response = await fetch("http://localhost:8080/upload", {
            method: "POST",
            body: formData
        });

        const result = await response.text();

        if (!response.ok) {
            throw new Error(result || "Backend request failed.");
        }

        if (!result.trim()) {
            throw new Error("The backend returned an empty prompt.");
        }

        // Display generated prompt on webpage
        promptText.textContent = result;

        resultSection.hidden = false;

        message.textContent = "Image analyzed successfully!";

        copyButton.textContent = "Copy prompt";

        // Scroll to generated prompt
        resultSection.scrollIntoView({
            behavior: "smooth",
            block: "nearest"
        });

    } catch (error) {

        console.error("Error:", error);

        message.textContent = "Failed to analyze image: " + error.message;

    } finally {

        analyzeButton.disabled = !selectedFile;
        removeButton.disabled = !selectedFile;

    }

});


// Copy generated prompt
copyButton.addEventListener("click", async function () {

    try {

        await navigator.clipboard.writeText(promptText.textContent);

        copyButton.textContent = "Copied!";

    } catch (error) {

        console.error("Copy error:", error);

        copyButton.textContent = "Copy failed";

    }

});
