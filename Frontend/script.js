
 // Get the required HTML elements
const imageInput = document.getElementById("imageInput");
const imagePreview = document.getElementById("imagePreview");
const analyzeButton = document.getElementById("analyzeButton");
const message = document.getElementById("message");
const removeButton = document.getElementById("removeButton");

// Store the selected image and its temporary preview URL
let imageURL = null;
let selectedFile = null;

// Create the generated prompt result section
const resultSection = document.createElement("section");
resultSection.className = "result-container";
resultSection.style.display = "none";

// Create the generated prompt heading
const resultHeading = document.createElement("h2");
resultHeading.className = "result-heading";
resultHeading.textContent = "02 / Your generated prompt";

// Create the element that displays the generated prompt
const promptText = document.createElement("div");
promptText.className = "prompt-text";

// Create the button for copying the generated prompt
const copyButton = document.createElement("button");
copyButton.className = "copy-button";
copyButton.textContent = "Copy prompt";

// Add the result elements to the result section
resultSection.appendChild(resultHeading);
resultSection.appendChild(promptText);
resultSection.appendChild(copyButton);

// Place the result section below the image controls
analyzeButton.parentElement.insertAdjacentElement("afterend", resultSection);


// Handle image selection and validate the uploaded file
function handleImage(file) {

    if (!file) {
        return;
    }

    // Allow only PNG, JPEG, and WebP images
    const allowedTypes = [
        "image/png",
        "image/jpeg",
        "image/webp"
    ];

    if (!allowedTypes.includes(file.type)) {
        removeImage();
        message.textContent = "Invalid file type. Please upload PNG, JPG, or WebP.";
        return;
    }

    // Reject images larger than 10 MB
    if (file.size > 10 * 1024 * 1024) {
        removeImage();
        message.textContent = "Image size must not exceed 10 MB.";
        return;
    }

    // Save the selected image
    selectedFile = file;

    // Release the previous preview URL before creating a new one
    if (imageURL !== null) {
        URL.revokeObjectURL(imageURL);
    }

    imageURL = URL.createObjectURL(file);

    // Display the selected image in the preview area
    imagePreview.innerHTML = `<img src="${imageURL}" alt="Uploaded image preview">`;

    // Update the upload status and enable the image controls
    message.textContent = "Image uploaded successfully!";
    analyzeButton.disabled = false;
    removeButton.disabled = false;

    // Hide the previous result when a new image is selected
    resultSection.style.display = "none";
    copyButton.textContent = "Copy prompt";
}


// Remove the selected image and reset the upload area
function removeImage() {

    // Release the temporary image preview URL
    if (imageURL !== null) {
        URL.revokeObjectURL(imageURL);
        imageURL = null;
    }

    // Clear the selected file
    imageInput.value = "";
    selectedFile = null;

    // Restore the empty preview placeholder
    imagePreview.innerHTML = `
        <div class="preview-placeholder">
            <span class="placeholder-symbol">＋</span>
            <p>Your image preview will appear here</p>
            <span>Drag an image into this area</span>
        </div>
    `;

    // Reset the upload controls and status message
    message.textContent = "";
    analyzeButton.disabled = true;
    removeButton.disabled = true;

    // Hide the previous generated prompt
    resultSection.style.display = "none";
    copyButton.textContent = "Copy prompt";
}


// Handle image selection through the file picker
imageInput.addEventListener("change", function () {

    const file = imageInput.files[0];

    handleImage(file);

});


// Allow an image to be dragged over the preview area
imagePreview.addEventListener("dragover", function (event) {

    event.preventDefault();

    imagePreview.classList.add("drag-over");

});


// Remove the drag-over appearance when the image leaves the preview area
imagePreview.addEventListener("dragleave", function () {

    imagePreview.classList.remove("drag-over");

});


// Handle an image dropped into the preview area
imagePreview.addEventListener("drop", function (event) {

    event.preventDefault();

    imagePreview.classList.remove("drag-over");

    const file = event.dataTransfer.files[0];

    handleImage(file);

});


// Remove the selected image when the remove button is clicked
removeButton.addEventListener("click", function () {

    removeImage();

});


// Send the selected image to the backend for prompt generation
analyzeButton.addEventListener("click", async function () {

    if (!selectedFile) {
        message.textContent = "Please upload an image first.";
        return;
    }

    // Add the selected image to the request
    const formData = new FormData();
    formData.append("image", selectedFile);

    try {

        // Disable the analyze button while the request is running
        analyzeButton.disabled = true;
        message.textContent = "Analyzing image... Please wait.";

        // Hide the previous result while generating a new prompt
        resultSection.style.display = "none";

        // Send the image to the Spring Boot backend
        const response = await fetch("http://localhost:8080/upload", {
            method: "POST",
            body: formData
        });

        // Read the generated prompt or error message
        const result = await response.text();

        // Handle unsuccessful backend responses
        if (!response.ok) {
            throw new Error(result);
        }

        // Display the generated prompt
        promptText.textContent = result;
        resultSection.style.display = "block";

        // Update the analysis status
        message.textContent = "Image analyzed successfully!";

        // Reset the copy button label
        copyButton.textContent = "Copy prompt";

        console.log("Generated prompt:", result);

    } catch (error) {

        // Display an error if image analysis fails
        console.error("Error:", error);

        message.textContent = "Failed to analyze image: " + error.message;

    } finally {

        // Enable analysis again if an image is still selected
        analyzeButton.disabled = !selectedFile;

    }

});


// Copy the generated prompt to the clipboard
copyButton.addEventListener("click", async function () {

    try {

        await navigator.clipboard.writeText(promptText.textContent);

        copyButton.textContent = "Copied!";

    } catch (error) {

        copyButton.textContent = "Copy failed";

        console.error("Copy error:", error);

    }

});
