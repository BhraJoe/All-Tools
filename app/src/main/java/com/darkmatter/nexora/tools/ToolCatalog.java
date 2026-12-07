package com.darkmatter.nexora.tools;

import com.darkmatter.nexora.models.Tool;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class ToolCatalog {
    private static final List<Tool> TOOLS = Arrays.asList(
            tool("pdf_reader", "PDF Reader", "Open and browse PDF documents", "PDF", "reader view document"),
            tool("pdf_merge", "PDF Merge", "Combine PDF files into one", "PDF", "join combine files"),
            tool("pdf_split", "PDF Split", "Split a PDF into separate pages", "PDF", "divide pages"),
            tool("pdf_to_images", "PDF to Images", "Render PDF pages as images", "PDF", "export png jpeg"),
            tool("images_to_pdf", "Images to PDF", "Turn selected images into a PDF", "PDF", "photo convert"),
            tool("pdf_extract", "PDF Page Extractor", "Extract selected PDF pages", "PDF", "extract range"),
            tool("image_compress", "Image Compressor", "Reduce image file size", "Image", "compress jpeg quality"),
            tool("image_resize", "Image Resizer", "Change image dimensions", "Image", "scale width height"),
            tool("image_crop", "Image Cropper", "Crop an image to a selection", "Image", "crop photo"),
            tool("image_format", "Image Format Converter", "Convert PNG, JPG or WEBP", "Image", "format type"),
            tool("image_size", "Image Size Calculator", "Estimate dimensions and file size", "Image", "pixels megabytes"),
            tool("qr_generate", "QR Code Generator", "Create a QR code from text or URL", "QR & Scanner", "barcode qrcode"),
            tool("qr_scan", "QR Code Scanner", "Scan QR codes with the camera", "QR & Scanner", "camera scan"),
            tool("barcode_scan", "Barcode Scanner", "Read common barcode formats", "QR & Scanner", "camera scan"),
            tool("word_count", "Word Counter", "Count words and paragraphs", "Text", "writing count words"),
            tool("character_count", "Character Counter", "Count characters with or without spaces", "Text", "length chars"),
            tool("case_convert", "Case Converter", "Convert uppercase, lowercase or title case", "Text", "upper lower title"),
            tool("text_reverse", "Text Reverser", "Reverse text character order", "Text", "reverse backwards"),
            tool("remove_spaces", "Remove Extra Spaces", "Clean extra whitespace", "Text", "trim whitespace"),
            tool("remove_duplicates", "Duplicate Line Remover", "Keep unique lines from text", "Text", "unique lines"),
            tool("password_generate", "Password Generator", "Generate strong secure passwords", "Security", "random secret"),
            tool("password_strength", "Password Strength Checker", "Check password security", "Security", "strong weak"),
            tool("random_number", "Random Number Generator", "Generate numbers in a range", "Security", "rng random"),
            tool("standard_calc", "Standard Calculator", "Perform everyday calculations", "Calculators", "arithmetic math"),
            tool("scientific_calc", "Scientific Calculator", "Perform scientific functions", "Calculators", "sin cos tan log"),
            tool("percentage_calc", "Percentage Calculator", "Find percentage values", "Calculators", "percent tax"),
            tool("age_calc", "Age Calculator", "Calculate age from birth date", "Calculators", "birthday years"),
            tool("bmi_calc", "BMI Calculator", "Calculate body mass index", "Calculators", "health weight"),
            tool("discount_calc", "Discount Calculator", "Calculate price after discount", "Calculators", "sale savings"),
            tool("unit_convert", "Unit Converter", "Convert length, weight and temperature", "Calculators", "unit measurement"),
            tool("notepad", "Notepad", "Write and save private notes", "Productivity", "note text"),
            tool("todo", "To-Do List", "Create and complete tasks", "Productivity", "task checklist"),
            tool("stopwatch", "Stopwatch", "Measure elapsed time", "Productivity", "timer clock"),
            tool("countdown", "Countdown Timer", "Count down from a duration", "Productivity", "timer alarm"),
            tool("date_calc", "Date Calculator", "Calculate the difference between dates", "Productivity", "days calendar")
    );

    private ToolCatalog() { }

    private static Tool tool(String id, String title, String description, String category, String keywords) {
        return new Tool(id, title, description, category, keywords);
    }

    public static List<Tool> getTools() {
        return Collections.unmodifiableList(new ArrayList<>(TOOLS));
    }

    public static Tool find(String id) {
        for (Tool tool : TOOLS) {
            if (tool.getId().equals(id)) return tool;
        }
        return null;
    }
}
