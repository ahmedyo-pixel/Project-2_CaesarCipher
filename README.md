# Caesar Cipher Pro — DecodeLabs Project 2

Caesar Cipher Pro is a comprehensive desktop application built with JavaFX. It is designed to encrypt, decrypt, and analyze text using classic substitution ciphers. The application features a modern user interface with real-time text processing, statistical analysis, and visual cryptography tools.

## Features

* **Multiple Cipher Algorithms:**
    * **Caesar Cipher:** Shift letters by a customizable key (1-25) using an interactive slider.
    * **Vigenère Cipher:** Encrypt and decrypt using a custom alphabetic keyword for polyalphabetic substitution.
    * **ROT13:** A quick-toggle for the standard 13-letter shift.
* **Real-Time Processing:** Text is automatically processed as you type or adjust the cipher keys, eliminating the need for manual execution in standard modes.
* **Cryptanalysis Tools:**
    * **Brute Force Attack:** Automatically tests and displays all 25 possible Caesar shifts for a given ciphertext to quickly find the decoded message.
    * **Frequency Analysis:** A dynamic, visual bar chart that displays letter frequencies in real-time to assist in code-breaking.
* **Visual Cipher Wheel:** An interactive, dynamically rendered wheel showing the current letter mapping for your active Caesar shift.
* **Live Text Statistics:** Instantly tracks character count, word count, total letters, and total symbols.
* **Convenience Tools:** One-click copy to clipboard and a quick-clear function for the workspace.

## Project Structure

* **`App.java`**: The main entry point. It initializes the JavaFX stage, sets the window dimensions, and loads the FXML and CSS stylesheets.
* **`MainController.java`**: The bridge between the user interface and the cryptography engine. It handles UI events, dynamic rendering (such as the cipher wheel and frequency bars), and real-time text processing.
* **`CaesarCipher.java`**: The core cryptographic utility class. It contains the mathematical logic for all encryption, decryption, brute-forcing, and frequency counting.

## Technologies Used

* **Language:** Java
* **UI Framework:** JavaFX (FXML, CSS)

## Getting Started

### Prerequisites
To run this application, you will need:
* **Java Development Kit (JDK)**: Version 11 or higher is recommended.
* **JavaFX SDK**: Make sure JavaFX is configured in your IDE or command-line environment.

### Running the Application
1.  Clone or download the project files to your local machine.
2.  Open the project in your preferred Java IDE (such as IntelliJ IDEA, Eclipse, or VS Code).
3.  Ensure your IDE is configured with the correct JavaFX module paths. If running via command line, include:
    `--module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml`
4.  Run the `App.java` class to launch the application.

## Usage

1.  **Select a Mode:** Choose between Caesar, Vigenère, or ROT13 using the toggle buttons at the top.
2.  **Set your Key:** Use the slider for the Caesar cipher or type a keyword for the Vigenère cipher. 
3.  **Input Text:** Type or paste your message into the input area. The output area will update automatically. 
4.  **Analyze:** View the letter frequencies in the bottom chart or use the "Brute Force" button if you are trying to decrypt a Caesar cipher without knowing the key.

---
*Developed as part of DecodeLabs Project 2.*
