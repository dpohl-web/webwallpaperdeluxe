// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "WebWallpaperPlugin",
    platforms: [.iOS(.v14)],
    products: [
        .library(
            name: "WebWallpaperPlugin",
            targets: ["WebWallPaperPlugin"])
    ],
    dependencies: [
        .package(url: "https://github.com/ionic-team/capacitor-swift-pm.git", from: "7.0.0")
    ],
    targets: [
        .target(
            name: "WebWallPaperPlugin",
            dependencies: [
                .product(name: "Capacitor", package: "capacitor-swift-pm"),
                .product(name: "Cordova", package: "capacitor-swift-pm")
            ],
            path: "ios/Sources/WebWallPaperPlugin"),
        .testTarget(
            name: "WebWallPaperPluginTests",
            dependencies: ["WebWallPaperPlugin"],
            path: "ios/Tests/WebWallPaperPluginTests")
    ]
)