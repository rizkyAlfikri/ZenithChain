# iOS App Icon Setup Instructions

## Current Status
The iOS app has been updated with the ZenithChain logo in:
- ✅ Home screen header (top-left)
- ✅ Splash screen
- ✅ Logo asset created in Assets.xcassets

## To Complete: App Icon (Home Screen Icon)

The app icon that appears on the iOS home screen requires PNG image files. Since we cannot generate PNG files programmatically, you need to create them manually.

### Option 1: Using Online Tools (Recommended)

1. **Export the SVG to PNG:**
   - Open `iosApp/iosApp/Assets.xcassets/ZenithChainLogo.imageset/zenithchain_logo.svg` in a browser or design tool
   - Export/convert it to a 1024x1024px PNG file with transparent background
   - You can use online tools like:
     - https://cloudconvert.com/svg-to-png
     - https://svgtopng.com/
     - Adobe Illustrator, Figma, or Sketch

2. **Add the PNG to AppIcon:**
   - Name the file `AppIcon.png`
   - Place it in: `iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/`
   - The AppIcon.appiconset/Contents.json is already configured to use a single 1024x1024 image

### Option 2: Using Design Software

If you have access to design software (Figma, Adobe XD, Sketch, etc.):

1. Import the Android vector drawable or SVG
2. Export as a 1024x1024px PNG with transparent background
3. Save as `AppIcon.png` in `iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/`

### Option 3: Using Xcode's Asset Catalog

1. Open `iosApp/iosApp.xcodeproj` in Xcode
2. Navigate to Assets.xcassets > AppIcon
3. Drag and drop a 1024x1024px PNG directly into the "App Store iOS 1024pt" slot
4. Xcode will automatically generate all required sizes

### After Adding the Icon

1. Clean build folder in Xcode (Cmd+Shift+K)
2. Rebuild the project (Cmd+B)
3. Delete the app from simulator/device
4. Reinstall to see the new icon

## Files Modified

1. **Created:**
   - `iosApp/iosApp/Components/ZenithChainLogo.swift` - SwiftUI logo component
   - `iosApp/iosApp/Assets.xcassets/ZenithChainLogo.imageset/` - Logo asset
   - `iosApp/iosApp/Assets.xcassets/ZenithChainLogo.imageset/zenithchain_logo.svg` - SVG version

2. **Updated:**
   - `iosApp/iosApp/Screens/HomeScreen.swift:126` - Header logo
   - `iosApp/iosApp/Screens/SplashScreen.swift:54` - Splash screen logo
   - `iosApp/iosApp/Info.plist:15-16` - App display name to "ZenithChain"

## Notes

- The logo is based on the Android drawable: `androidApp/src/main/res/drawable/ic_zenith_chain_logo.xml`
- The SwiftUI component renders the logo identically to the Android version
- The SVG asset can be used in SwiftUI with `Image("ZenithChainLogo")` if needed
