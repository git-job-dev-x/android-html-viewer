package com.app.htmlviewer;

import android.Manifest;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.LinearLayout;
import android.app.AlertDialog;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import java.util.Arrays;
import java.util.Comparator;

import android.text.InputType;

public class MainActivity extends AppCompatActivity {
    private static final int REQUEST_CODE_WRITE_EXTERNAL_STORAGE = 1;
    private EditText htmlInput;
    private EditText tempHtmlInput;
    private EditText currentHtmlInput;
    private Spinner htmlFileSpinner;
    private ArrayList<String> htmlFiles;
    private Button saveButton;
    private Button pasteEndButton;
    private Button pasteEndScriptButton;
    private Button pasteAtButton;
    private Button copyAllButton;
    private Button copyScriptButton;
    private Button copyScriptAtButton;
    private Button newButton;
    private Button clearButton;
    private Button clearScriptButton;
    private Button clearScriptAtButton;
    private Button restoreButton;
    private ClipboardManager clipboardManager;
    private String oldHtmlContent = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ScrollView htmlInputScroll = findViewById(R.id.htmlInputScroll);
        htmlInput = findViewById(R.id.htmlInput);
        ScrollView tempHtmlInputScroll = findViewById(R.id.tempHtmlInputScroll);
        tempHtmlInput = findViewById(R.id.tempHtmlInput);
        htmlFileSpinner = findViewById(R.id.htmlFileSpinner);
        Button runButton = findViewById(R.id.runButton);
        saveButton = findViewById(R.id.saveButton); // Initialize saveButton
        Button saveNewButton = findViewById(R.id.saveNewButton);
        Button loadButton = findViewById(R.id.loadButton);
        Button renameButton = findViewById(R.id.renameButton); // Initialize renameButton
        pasteEndButton = findViewById(R.id.pasteEndButton); // Initialize pasteEndButton
        pasteEndScriptButton = findViewById(R.id.pasteEndScriptButton);
        pasteAtButton = findViewById(R.id.pasteAtButton);
        copyAllButton = findViewById(R.id.copyAllButton);
        copyScriptButton = findViewById(R.id.copyScriptButton);
        copyScriptAtButton = findViewById(R.id.copyScriptAtButton);
        newButton = findViewById(R.id.newButton);
        clearButton = findViewById(R.id.clearButton);
        clearScriptButton = findViewById(R.id.clearScriptButton);
        clearScriptAtButton = findViewById(R.id.clearScriptAtButton);
        restoreButton = findViewById(R.id.restoreButton);

        Button buttonMenuFile = findViewById(R.id.button_menu_file);
        Button buttonMenuEdit = findViewById(R.id.button_menu_edit);
        LinearLayout fileSubmenu = findViewById(R.id.file_submenu);
        LinearLayout editSubmenu = findViewById(R.id.edit_submenu);

        buttonMenuFile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Toggle Copy submenu visibility
                if (fileSubmenu.getVisibility() == View.GONE) {
                    fileSubmenu.setVisibility(View.VISIBLE);
                    editSubmenu.setVisibility(View.GONE);
                } else {
                    fileSubmenu.setVisibility(View.GONE);
                }
            }
        });

        buttonMenuEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Toggle Edit submenu visibility
                if (editSubmenu.getVisibility() == View.GONE) {
                    editSubmenu.setVisibility(View.VISIBLE);
                    fileSubmenu.setVisibility(View.GONE);
                } else {
                    editSubmenu.setVisibility(View.GONE);
                }
            }
        });

        currentHtmlInput = htmlInput;

        Button buttonToggleTempHtmlInput = findViewById(R.id.buttonToggleTempHtmlInput);

        buttonToggleTempHtmlInput.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Toggle temp html input visibility
                if (tempHtmlInputScroll.getVisibility() == View.GONE) {
                    currentHtmlInput = tempHtmlInput;
                    tempHtmlInputScroll.setVisibility(View.VISIBLE);
                    htmlInputScroll.setVisibility(View.GONE);
                } else {
                    currentHtmlInput = htmlInput;
                    tempHtmlInputScroll.setVisibility(View.GONE);
                    htmlInputScroll.setVisibility(View.VISIBLE);
                }

                // Clear restore when toggling temporary html text area
                oldHtmlContent = "";
                restoreButton.setEnabled(false);
            }
        });

        htmlInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        tempHtmlInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS | InputType.TYPE_TEXT_FLAG_MULTI_LINE);

        // Initialize clipboard manager
        clipboardManager = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);

        htmlFiles = new ArrayList<>();

        // Check for permissions
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQUEST_CODE_WRITE_EXTERNAL_STORAGE);
        } else {
            loadHtmlFiles(); // Load files if permission is already granted
        }

        // Set up smart paste button click listener
        pasteEndButton.setOnClickListener(v -> {
            oldHtmlContent = currentHtmlInput.getText().toString();
            restoreButton.setEnabled(true);

            performPasteEnd();
        });
        
        // Set up smart script paste button click listener
        pasteEndScriptButton.setOnClickListener(v -> {
            oldHtmlContent = currentHtmlInput.getText().toString();
            restoreButton.setEnabled(true);

            performPasteEndScript();
        });

        pasteAtButton.setOnClickListener(v -> {
            // Get clipboard content
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            String clipboardText = clipboard.getPrimaryClip().getItemAt(0).getText().toString();
    
            replaceScriptAtCursor(clipboardText);
        });

        copyAllButton.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Copied Text", currentHtmlInput.getText().toString());
            clipboard.setPrimaryClip(clip);
        
            // Optional: Show a Toast message to inform the user
            Toast.makeText(this, "Text copied to clipboard", Toast.LENGTH_SHORT).show();
        });

        copyScriptButton.setOnClickListener(v -> {
            // Get the HTML input text
            String htmlText = currentHtmlInput.getText().toString();

            // Use a regular expression to find text between <script> and </script> tags
            String scriptContent = "";
            Pattern pattern = Pattern.compile("<script.*?>(.*?)</script>", Pattern.DOTALL);
            Matcher matcher = pattern.matcher(htmlText);
            
            if (matcher.find()) {
                // Get the content between the <script> tags
                scriptContent = matcher.group(1);
            }

            // Copy the extracted script content to the clipboard
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Copied Script", scriptContent);
            clipboard.setPrimaryClip(clip);

            // Optional: Show a Toast message to inform the user
            Toast.makeText(this, "Script copied to clipboard", Toast.LENGTH_SHORT).show();
        });

        copyScriptAtButton.setOnClickListener(v -> {
            String text = currentHtmlInput.getText().toString();
            int cursorPosition = currentHtmlInput.getSelectionStart();
            
            // Find the start of the current line
            int lineStart = text.lastIndexOf("\n", cursorPosition - 1) + 1;
            if (lineStart == 0) lineStart = 0; // Handle first line
            
            // Find opening brace or bracket on or after current line
            int openCurlyPos = findNonCommentedChar(text, '{', lineStart);
            int openSquarePos = findNonCommentedChar(text, '[', lineStart);
            
            // Determine which comes first (if any)
            int openPos = -1;
            char openChar = ' ';
            char closeChar = ' ';

            if (openCurlyPos != -1 && (openSquarePos == -1 || openCurlyPos < openSquarePos)) {
                openPos = openCurlyPos;
                openChar = '{';
                closeChar = '}';
            } else if (openSquarePos != -1) {
                openPos = openSquarePos;
                openChar = '[';
                closeChar = ']';
            }

            if (openPos == -1) return; // No opening brace or bracket found

            // Find matching closing character (accounting for nesting)
            int count = 1;
            int closePos = openPos + 1;
            
            while (count > 0 && closePos < text.length()) {
                // Check if we're on a commented line
                int lineStartPos = text.lastIndexOf("\n", closePos - 1) + 1;
                int lineEndPos = text.indexOf("\n", closePos);
                if (lineEndPos == -1) lineEndPos = text.length();
                
                String currentLine = text.substring(lineStartPos, lineEndPos).trim();
                boolean isCommentedLine = currentLine.startsWith("//");
                
                if (!isCommentedLine) {
                    if (text.charAt(closePos) == openChar) {
                        count++;
                    } else if (text.charAt(closePos) == closeChar) {
                        count--;
                    }
                }
                closePos++;
            }

            if (count > 0) return; // No matching closing character

            closePos--; // Adjust position to point at the actual closing character
            
            // Extract the line content plus body
            String contentToCopy = text.substring(lineStart, closePos + 1);
            
            // Copy to clipboard
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Code Snippet", contentToCopy);
            clipboard.setPrimaryClip(clip);

            Toast.makeText(this, "Code copied to clipboard", Toast.LENGTH_SHORT).show();
        });

        runButton.setOnClickListener(v -> {
            String htmlContent = htmlInput.getText().toString();
            Intent intent = new Intent(MainActivity.this, WebViewActivity.class);
            intent.putExtra("HTML_CONTENT", htmlContent);
            startActivity(intent);
        });

        saveButton.setOnClickListener(v -> {
            String selectedFileName = (String) htmlFileSpinner.getSelectedItem();
            if (selectedFileName != null) {
                String htmlContent = htmlInput.getText().toString();
                saveHtmlFile(selectedFileName, htmlContent); // Save to selected file
                // Do not refresh the dropdown list here
            }
            Toast.makeText(this, "Saved " + selectedFileName, Toast.LENGTH_SHORT).show();
        });

        saveNewButton.setOnClickListener(v -> {
            String htmlContent = htmlInput.getText().toString();
            String latestFileName = saveNewHtmlFile(htmlContent); // Save as a new file and get the filename
            loadHtmlFiles(); // Refresh the dropdown list
            // Select the latest file in the dropdown
            htmlFileSpinner.setSelection(htmlFiles.indexOf(latestFileName)); // Select the latest file
            saveButton.setEnabled(true); // Enable Save button after saving new file
            oldHtmlContent = "";
            restoreButton.setEnabled(false);
            Toast.makeText(this, "Saved new file " + latestFileName, Toast.LENGTH_SHORT).show();
        });

        loadButton.setOnClickListener(v -> {
            String selectedFileName = (String) htmlFileSpinner.getSelectedItem();
            if (selectedFileName != null) {
                loadHtmlFileIntoTextArea(selectedFileName);
                saveButton.setEnabled(true); // Enable Save button after loading file
                oldHtmlContent = "";
                restoreButton.setEnabled(false);
            }
        });

        renameButton.setOnClickListener(v -> showRenameDialog()); // Set up rename button click listener

        newButton.setOnClickListener(v -> {
            htmlInput.setText(""); // Clear
            String htmlContent = htmlInput.getText().toString();
            String latestFileName = saveNewHtmlFile(htmlContent); // Save as a new file and get the filename
            loadHtmlFiles(); // Refresh the dropdown list
            // Select the latest file in the dropdown
            htmlFileSpinner.setSelection(htmlFiles.indexOf(latestFileName)); // Select the latest file
            saveButton.setEnabled(true); // Enable Save button after saving new file
            oldHtmlContent = "";
            restoreButton.setEnabled(false);
            Toast.makeText(this, "New file " + latestFileName, Toast.LENGTH_SHORT).show();
        });

        clearButton.setOnClickListener(v -> {
            if (oldHtmlContent.isEmpty()) {
                oldHtmlContent = currentHtmlInput.getText().toString();
                restoreButton.setEnabled(true);
            }

            currentHtmlInput.setText("");
        });

        clearScriptButton.setOnClickListener(v -> {
            if (oldHtmlContent.isEmpty()) {
                oldHtmlContent = currentHtmlInput.getText().toString();
                restoreButton.setEnabled(true);
            }

            String htmlContent = currentHtmlInput.getText().toString();

            // Use a regular expression to clear content between <script> and </script> tags
            String updatedHtmlText = htmlContent.replaceAll("(?si)<script.*?>.*?</script>", "<script></script>");

            // Set the updated HTML text back to the input
            currentHtmlInput.setText(updatedHtmlText);

            // Move the cursor to the end (scroll at end)
            currentHtmlInput.setSelection(currentHtmlInput.getText().length());

            // Optional: Show a Toast message to inform the user
            Toast.makeText(this, "Script content cleared", Toast.LENGTH_SHORT).show();
        });

        clearScriptAtButton.setOnClickListener(v -> {
            oldHtmlContent = currentHtmlInput.getText().toString();
            restoreButton.setEnabled(true);

            replaceScriptAtCursor("");
        });

        restoreButton.setOnClickListener(v -> {
            currentHtmlInput.setText(oldHtmlContent);
            oldHtmlContent = "";
            restoreButton.setEnabled(false);
        });

        htmlFileSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Do nothing on selection
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
    }

    private void performPasteEnd() {
        if (clipboardManager != null && clipboardManager.hasPrimaryClip()) {
            if (clipboardManager.getPrimaryClip().getItemCount() > 0) {
                String clipText = clipboardManager.getPrimaryClip().getItemAt(0).getText().toString();
                String currentText = currentHtmlInput.getText().toString();        

                // Combine the text using smart algorithm
                String combinedText = combineJSCode(currentText, clipText);
                
                // Set the combined text back to EditText
                currentHtmlInput.setText(combinedText);

                // Move the cursor to the end (scroll at end)
                currentHtmlInput.setSelection(currentHtmlInput.getText().length());
            }
        } else {
            Toast.makeText(this, "Nothing to paste", Toast.LENGTH_SHORT).show();
        }
    }

    private void performPasteEndScript() {
        if (clipboardManager != null && clipboardManager.hasPrimaryClip()) {
            if (clipboardManager.getPrimaryClip().getItemCount() > 0) {
                String clipText = clipboardManager.getPrimaryClip().getItemAt(0).getText().toString();
                String currentText = currentHtmlInput.getText().toString();

                // Find the index of the <script> tag
                int scriptStartIndex = currentText.indexOf("<script>");
                int scriptEndIndex = currentText.indexOf("</script>");

                // Get the string before the <script> tag
                String beforeScript = currentText.substring(0, scriptStartIndex);
                // Get the string after the </script> tag
                String afterScript = currentText.substring(scriptEndIndex + "</script>".length());

                // Use a regular expression to find text between <script> and </script> tags
                String scriptContent = "";
                Pattern pattern = Pattern.compile("<script.*?>(.*?)</script>", Pattern.DOTALL);
                Matcher matcher = pattern.matcher(currentText);
                
                if (matcher.find()) {
                    // Get the content between the <script> tags
                    scriptContent = matcher.group(1);
                }
     
                // Combine the text using smart algorithm
                String combinedText = combineJSCode(scriptContent, clipText);

                String updatedHtmlContent = beforeScript + "<script>" + combinedText + "</script>" + afterScript;

                // Set the combined text back to EditText
                currentHtmlInput.setText(updatedHtmlContent);

                // Move the cursor to the end (scroll at end)
                currentHtmlInput.setSelection(currentHtmlInput.getText().length());
            }
    } else {
            Toast.makeText(this, "Nothing to paste", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Smart code combining function that detects overlaps and merges code intelligently
     */
    private String combineJSCode(String text1, String text2) {
        // Handle the case where either string is empty
        if (text1.isEmpty()) return text2;
        if (text2.isEmpty()) return text1;
        
        // Split texts into lines for processing
        String[] lines1 = text1.split("\n", -1);
        String[] lines2 = text2.split("\n", -1);
        
        // First check if text2 starts with a partial line from text1's last line
        String lastLine1 = lines1[lines1.length - 1].trim();
        // String lastLine1 = lines1[lines1.length - 1];
        String firstLine2 = lines2[0].trim();
        String lastLine1WithWhitespace = lines1[lines1.length - 1];
        String firstLine2WithWhitespace = lines2[0];
        
        // Get the indentation from the first line of text2 to preserve formatting
        String indentation = "";
        for (int i = 0; i < firstLine2WithWhitespace.length(); i++) {
            if (Character.isWhitespace(firstLine2WithWhitespace.charAt(i))) {
                indentation += firstLine2WithWhitespace.charAt(i);
            } else {
                break;
            }
        }
        
        if (firstLine2.startsWith(lastLine1) && !lastLine1.isEmpty()) {
            // We have a direct continuation (ignoring whitespace)
            StringBuilder result = new StringBuilder();
            
            // Add all lines from text1 except the last one
            for (int i = 0; i < lines1.length - 1; i++) {
                result.append(lines1[i]).append("\n");
            }
            
            // Add the combined line, preserving the indentation from text2
            result.append(indentation).append(firstLine2);
            
            // Add remaining lines from text2
            for (int i = 1; i < lines2.length; i++) {
                result.append("\n").append(lines2[i]);
            }
            
            return result.toString();
        }
        
        // Check if last line of text1 is a prefix of first line of text2 (ignoring whitespace)
        if (lastLine1.length() < firstLine2.length() && 
            firstLine2.substring(0, lastLine1.length()).equals(lastLine1) && 
            !lastLine1.isEmpty()) {
            
            StringBuilder result = new StringBuilder();
            
            // Add all lines from text1 except the last one
            for (int i = 0; i < lines1.length - 1; i++) {
                result.append(lines1[i]).append("\n");
            }
            
            // Add the combined line, preserving the indentation from text2
            result.append(indentation).append(firstLine2);
            
            // Add remaining lines from text2
            for (int i = 1; i < lines2.length; i++) {
                result.append("\n").append(lines2[i]);
            }
            
            return result.toString();
        }
        
        // If no partial matches, fall back to the original overlap detection logic
        int overlapIndex = -1;
        int overlapLength = 0;
        
        // Try to find complete line overlaps (ignoring whitespace)
        for (int i = 0; i < lines1.length; i++) {
            if (lines1[i].trim().equals(lines2[0].trim())) {
                int potentialOverlap = 0;
                while (i + potentialOverlap < lines1.length && 
                    potentialOverlap < lines2.length && 
                    lines1[i + potentialOverlap].trim().equals(lines2[potentialOverlap].trim())) {
                    potentialOverlap++;
                }
                
                if (potentialOverlap > overlapLength) {
                    overlapIndex = i;
                    overlapLength = potentialOverlap;
                }
            }
        }
        
        // Combine the texts based on overlap
        StringBuilder result = new StringBuilder();
        
        if (overlapIndex == -1) {
            // No overlap found, just concatenate
            result.append(text1);
            if (!text1.isEmpty() && !text1.endsWith("\n")) {
                result.append("\n");
            }
            result.append(text2);
        } else {
            // Add text1 up to the overlap
            for (int i = 0; i < overlapIndex; i++) {
                result.append(lines1[i]).append("\n");
            }
            
            // Add the overlapping part from text2 (to preserve its formatting)
            for (int i = 0; i < overlapLength; i++) {
                result.append(lines2[i]);
                if (i < overlapLength - 1) {
                    result.append("\n");
                }
            }
            
            // Add the non-overlapping part of text2
            if (overlapLength < lines2.length) {
                result.append("\n");
                for (int i = overlapLength; i < lines2.length; i++) {
                    result.append(lines2[i]);
                    if (i < lines2.length - 1) {
                        result.append("\n");
                    }
                }
            }
        }
        
        return result.toString();
    }

    private void replaceScriptAtCursor(String script) {
        String text = currentHtmlInput.getText().toString();
        int cursorPosition = currentHtmlInput.getSelectionStart();

        // Find the start and end of the current line
        int lineStart = text.lastIndexOf("\n", cursorPosition - 1) + 1;
        if (lineStart == 0) lineStart = 0; // Handle first line
        int lineEnd = text.indexOf("\n", cursorPosition);
        if (lineEnd == -1) lineEnd = text.length(); // Handle last line

        // Check only the current line for opening bracket, ignoring commented sections
        String currentLine = text.substring(lineStart, lineEnd);
        
        // Find first non-commented opening brackets
        int openPosInLine = findNonCommentedCharInLine(currentLine, '{');
        int openSquarePosInLine = findNonCommentedCharInLine(currentLine, '[');

        // Determine which comes first in the line (if any)
        int openPosInLineRelative = -1;
        char openChar = ' ';
        char closeChar = ' ';

        if (openPosInLine != -1 && (openSquarePosInLine == -1 || openPosInLine < openSquarePosInLine)) {
            openPosInLineRelative = openPosInLine;
            openChar = '{';
            closeChar = '}';
        } else if (openSquarePosInLine != -1) {
            openPosInLineRelative = openSquarePosInLine;
            openChar = '[';
            closeChar = ']';
        }

        if (openPosInLineRelative == -1) {
            // No braces/brackets found on current line, just paste at cursor
            int start = Math.max(0, currentHtmlInput.getSelectionStart());
            int end = Math.max(0, currentHtmlInput.getSelectionEnd());
            currentHtmlInput.getText().replace(start, end, script);
            return;
        }

        // Convert relative position to absolute position
        int openPos = lineStart + openPosInLineRelative;

        // Find matching closing character (accounting for nesting)
        int count = 1;
        int closePos = openPos + 1;

        while (count > 0 && closePos < text.length()) {
            // Check if we're on a commented line
            int currentLineStart = text.lastIndexOf("\n", closePos - 1) + 1;
            int currentLineEnd = text.indexOf("\n", closePos);
            if (currentLineEnd == -1) currentLineEnd = text.length();
            
            String lineToCheck = text.substring(currentLineStart, currentLineEnd).trim();
            boolean isCommentedLine = lineToCheck.startsWith("//");
            
            if (!isCommentedLine) {
                if (text.charAt(closePos) == openChar) {
                    count++;
                } else if (text.charAt(closePos) == closeChar) {
                    count--;
                }
            }
            closePos++;
        }

        if (count > 0) {
            // No matching closing character, just paste at cursor
            int start = Math.max(0, currentHtmlInput.getSelectionStart());
            int end = Math.max(0, currentHtmlInput.getSelectionEnd());
            currentHtmlInput.getText().replace(start, end, script);
            return;
        }
        closePos--; // Adjust position to point at the actual closing character

        // Replace from line start to closing bracket
        String newText = text.substring(0, lineStart) + script + text.substring(closePos + 1);
        currentHtmlInput.setText(newText);

        // Set cursor after the pasted content
        currentHtmlInput.setSelection(lineStart + script.length());
    }

    // Helper method to find a character that isn't on a commented line
    private int findNonCommentedChar(String text, char target, int startPos) {
        int pos = startPos;
        while (pos < text.length()) {
            // Find the next occurrence of the target character
            pos = text.indexOf(target, pos);
            if (pos == -1) return -1; // Not found
            
            // Check if it's on a commented line
            int lineStartPos = text.lastIndexOf("\n", pos - 1) + 1;
            String linePrefix = text.substring(lineStartPos, pos).trim();
            
            if (!linePrefix.startsWith("//")) {
                return pos; // Found a non-commented occurrence
            }
            
            // Move past this occurrence
            pos++;
        }
        return -1; // Not found
    }

    // Helper method to find a character in a line that isn't commented out
    private int findNonCommentedCharInLine(String line, char target) {
        int commentPos = line.indexOf("//");
        int targetPos = line.indexOf(target);
        
        // If no comment or target is before comment
        if (commentPos == -1 || (targetPos != -1 && targetPos < commentPos)) {
            return targetPos;
        }
        
        return -1; // Target is after comment or not found
    }

    private void loadHtmlFiles() {
        htmlFiles.clear();
        File dir = getExternalFilesDir(null);
        if (dir != null && dir.listFiles() != null) {
            // Get all HTML files
            File[] files = dir.listFiles((file, name) -> name.endsWith(".html"));

            // Sort files by last modified date
            if (files != null) {
                Arrays.sort(files, new Comparator<File>() {
                    @Override
                    public int compare(File f1, File f2) {
                        // Compare by last modified date
                        return Long.compare(f2.lastModified(), f1.lastModified()); // Descending order
                    }
                });

                // Add sorted file names to the list
                for (File file : files) {
                    htmlFiles.add(file.getName());
                }
            }
        }

        // Set up the adapter
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, htmlFiles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        htmlFileSpinner.setAdapter(adapter);
    }

    private void saveHtmlFile(String fileName, String htmlContent) {
        File file = new File(getExternalFilesDir(null), fileName);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(htmlContent.getBytes());
            fos.close();
            // Do not refresh the dropdown list here
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String saveNewHtmlFile(String htmlContent) {
        String fileName = "my_html_file_" + System.currentTimeMillis() + ".html";
        saveHtmlFile(fileName, htmlContent); // Use the existing method to save
        return fileName; // Return the filename
    }

    private void loadHtmlFileIntoTextArea(String fileName) {
        File file = new File(getExternalFilesDir(null), fileName);
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] data = new byte[(int) file.length()];
            fis.read(data);
            String htmlContent = new String(data);
            htmlInput.setText(htmlContent); // Set the content to the EditText
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showRenameDialog() {
        String selectedFileName = (String) htmlFileSpinner.getSelectedItem();
        if (selectedFileName == null) {
            Toast.makeText(this, "No file selected", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create an EditText for the new file name
        final EditText input = new EditText(this);
        input.setText(selectedFileName); // Set current file name as default
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Rename File")
                .setMessage("Enter new file name:")
                .setView(input)
                .setPositiveButton("OK", (dialog1, which) -> {
                    String newFileName = input.getText().toString().trim();
                    if (!newFileName.isEmpty() && !newFileName.equals(selectedFileName)) {
                        renameHtmlFile(selectedFileName, newFileName);
                    } else {
                        Toast.makeText(this, "Invalid file name", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", (dialog12, which) -> dialog12.cancel())
                .create();
        dialog.show();
    }

    private void renameHtmlFile(String oldFileName, String newFileName) {
        File oldFile = new File(getExternalFilesDir(null), oldFileName);
        File newFile = new File(getExternalFilesDir(null), newFileName);

        if (oldFile.renameTo(newFile)) {
            Toast.makeText(this, "File renamed successfully", Toast.LENGTH_SHORT).show();
            loadHtmlFiles(); // Refresh the dropdown list

            // Select the newly renamed file in the dropdown
            htmlFileSpinner.setSelection(htmlFiles.indexOf(newFile.getName()));
        } else {
            Toast.makeText(this, "Failed to rename file", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_WRITE_EXTERNAL_STORAGE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadHtmlFiles(); // Load files if permission is granted
            } else {
                // Handle the case where permission is denied
                // You can show a message to the user or disable certain features
            }
        }
    }
}