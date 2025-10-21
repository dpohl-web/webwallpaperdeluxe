#!/bin/bash
set -e

echo "🔧 Starting webwallpaper build process..."

# 1. Plugin neu bauen
echo "📦 Building plugin..."
cd web-wallpaper-plugin
npm run build
echo "✅ Plugin build completed"

# 2. Plugin in der App neu installieren
echo "🔄 Installing plugin in app..."
cd ..
npm install ./web-wallpaper-plugin
echo "✅ Plugin installed"

# 3. Capacitor synchronisieren
echo "🔗 Syncing Capacitor..."
npx cap sync android
echo "✅ Capacitor sync completed"

# 4. Android-Build
echo "📱 Building Android app..."
cd android
./gradlew clean build
echo "✅ Android build completed"

echo "🎉 Build process finished successfully!"
cd ..
npm run runandroid
