# All Tools - Feature Report

Package: `com.darkmatter.nexora`

Developer: DarkMatter

## Implemented

- Material 3 light and dark themes
- Five-section bottom navigation with fragment state retention
- Searchable dashboard covering PDF, image, QR, text, security, calculator and productivity tools
- Standard and scientific expression calculations
- Word and character counters
- Text case conversion, reversal, whitespace cleanup and duplicate-line removal
- Password generation and strength checking
- Random number generation
- Percentage, age, BMI and discount calculators
- Length, weight and temperature unit conversion
- Notepad and task persistence
- Stopwatch, countdown timer and date difference
- QR code generation, saving and sharing
- Camera QR/barcode scanning
- PDF reader preview
- PDF merge, split, page extraction and PDF-to-image conversion
- Images-to-PDF conversion
- Image preview, compression, resizing, crop preparation, format conversion and size calculation
- Room database for favorites, recent tools, search history, notes, tasks and calculator history
- Settings for theme, history clearing, sharing, rating and policy disclosures
- AdMob test ID configuration

## Architecture

- Activities: `MainActivity`, `ToolActivity`, `PdfToolActivity`, `ImageToolActivity`, `QrScannerActivity`
- Fragments: Home, Explore, Favorites, History and Settings
- Room entities, DAO, database and repository
- Shared tool catalog and expression engine
- View Binding and Material 3 resources
