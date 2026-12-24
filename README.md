# PromptReverse

**An Image Reverse-Prompt Engineering System**

PromptReverse is a web application that analyzes an uploaded image and generates a detailed text prompt describing its visual elements. The generated prompt can be used as a starting point for AI image generation.

## What It Does

- Upload an image from your device.
- Preview the selected image.
- Validate image type and file size.
- Analyze the image using Google's Gemini API.
- Generate a detailed image-generation prompt.
- Copy the generated prompt to the clipboard.

## Tech Stack

**Frontend**
- HTML
- CSS
- JavaScript

**Backend**
- Java
- Spring Boot
- REST API

**AI Integration**
- Google Gemini API

**Development Tools**
- Visual Studio Code
- Git and GitHub
- Maven

## How It Works

1. The user uploads an image through the frontend.
2. JavaScript sends the image to the Spring Boot backend.
3. The backend processes the image and sends it to the Gemini API.
4. Gemini analyzes the visual content and generates a descriptive prompt.
5. The backend returns the generated prompt to the frontend.
6. The user can view and copy the result.

## Project Structure

```text
PromptReverse/
├── Backend/
│   ├── src/
│   ├── pom.xml
│   ├── mvnw
│   └── mvnw.cmd
│
├── Frontend/
│   ├── index.html
│   ├── style.css
│   └── script.js
│
├── .gitignore
└── README.md
```

## Running the Project Locally

### Prerequisites

- Java and Maven-compatible environment
- Google Gemini API key
- Visual Studio Code (recommended)

### 1. Clone the repository

```bash
git clone https://github.com/whimsybug/PromptReverse.git
cd PromptReverse
```

### 2. Configure the API key

Set your Gemini API key as an environment variable.

In PowerShell:

```powershell
$env:GEMINI_API_KEY="YOUR_API_KEY"
```

Replace `YOUR_API_KEY` with your actual API key. Do not commit or share it.

### 3. Start the backend

Open a terminal inside the `Backend` folder and run:

```powershell
.\mvnw.cmd spring-boot:run
```

The backend runs on:

```text
http://localhost:8080
```

### 4. Start the frontend

Open the `Frontend` folder using VS Code and launch `index.html` with the Live Server extension.

The frontend should run at:

```text
http://127.0.0.1:5500
```

## Why I Built This

PromptReverse is a personal learning project and part of my journey into software development.

As a beginner, I wanted to move beyond learning programming concepts individually and understand how they work together in a real application.

While building this project, I explored HTML, CSS, JavaScript, Java, Spring Boot, API integration, Git, and other development concepts.

My approach is simple: **learn by building, experiment, understand mistakes, solve problems, and improve along the way.**

This project is not the destination; it is part of the learning process.

## Current Status

The core image-upload, analysis, prompt-generation, and copy functionality has been implemented and tested.

This project will continue to evolve as I learn and explore more technologies.