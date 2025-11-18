import SwiftUI

struct ZenithChainLogo: View {
    var size: CGFloat = 40

    var body: some View {
        Canvas { context, canvasSize in
            let scale = size / 100.0

            // Mountain peak (Zenith) - filled triangle with gradient
            let peakPath = Path { path in
                path.move(to: CGPoint(x: 50 * scale, y: 20 * scale))
                path.addLine(to: CGPoint(x: 70 * scale, y: 50 * scale))
                path.addLine(to: CGPoint(x: 50 * scale, y: 42 * scale))
                path.addLine(to: CGPoint(x: 30 * scale, y: 50 * scale))
                path.closeSubpath()
            }

            let peakGradient = LinearGradient(
                colors: [
                    Color(red: 0.23, green: 0.51, blue: 0.96),  // #3B82F6
                    Color(red: 0.55, green: 0.36, blue: 0.96),  // #8B5CF6
                    Color(red: 0.02, green: 0.71, blue: 0.83)   // #06B6D4
                ],
                startPoint: UnitPoint(x: 0.3, y: 0.2),
                endPoint: UnitPoint(x: 0.7, y: 0.5)
            )
            context.fill(peakPath, with: .linearGradient(
                Gradient(colors: [
                    Color(red: 0.23, green: 0.51, blue: 0.96),
                    Color(red: 0.55, green: 0.36, blue: 0.96),
                    Color(red: 0.02, green: 0.71, blue: 0.83)
                ]),
                startPoint: CGPoint(x: 30 * scale, y: 20 * scale),
                endPoint: CGPoint(x: 70 * scale, y: 50 * scale)
            ))

            // Connecting line from center to bottom left
            let leftLinePath = Path { path in
                path.move(to: CGPoint(x: 45 * scale, y: 55 * scale))
                path.addLine(to: CGPoint(x: 35 * scale, y: 68 * scale))
            }
            context.stroke(leftLinePath, with: .linearGradient(
                Gradient(colors: [
                    Color(red: 0.38, green: 0.65, blue: 0.98),  // #60A5FA
                    Color(red: 0.55, green: 0.36, blue: 0.96)   // #8B5CF6
                ]),
                startPoint: CGPoint(x: 45 * scale, y: 55 * scale),
                endPoint: CGPoint(x: 35 * scale, y: 68 * scale)
            ), style: StrokeStyle(lineWidth: 3 * scale, lineCap: .round))

            // Connecting line from center to bottom right
            let rightLinePath = Path { path in
                path.move(to: CGPoint(x: 55 * scale, y: 55 * scale))
                path.addLine(to: CGPoint(x: 65 * scale, y: 68 * scale))
            }
            context.stroke(rightLinePath, with: .linearGradient(
                Gradient(colors: [
                    Color(red: 0.38, green: 0.65, blue: 0.98),
                    Color(red: 0.55, green: 0.36, blue: 0.96)
                ]),
                startPoint: CGPoint(x: 55 * scale, y: 55 * scale),
                endPoint: CGPoint(x: 65 * scale, y: 68 * scale)
            ), style: StrokeStyle(lineWidth: 3 * scale, lineCap: .round))

            // Top center chain link (circle)
            let topCircle = Path { path in
                path.addEllipse(in: CGRect(
                    x: (50 - 8) * scale,
                    y: (42 - 8) * scale,
                    width: 16 * scale,
                    height: 16 * scale
                ))
            }
            context.stroke(topCircle, with: .linearGradient(
                Gradient(colors: [
                    Color(red: 0.38, green: 0.65, blue: 0.98),
                    Color(red: 0.55, green: 0.36, blue: 0.96)
                ]),
                startPoint: CGPoint(x: 42 * scale, y: 42 * scale),
                endPoint: CGPoint(x: 58 * scale, y: 42 * scale)
            ), style: StrokeStyle(lineWidth: 3 * scale))

            // Left chain link
            let leftCircle = Path { path in
                path.addEllipse(in: CGRect(
                    x: (30 - 8) * scale,
                    y: (50 - 8) * scale,
                    width: 16 * scale,
                    height: 16 * scale
                ))
            }
            context.stroke(leftCircle, with: .linearGradient(
                Gradient(colors: [
                    Color(red: 0.38, green: 0.65, blue: 0.98),
                    Color(red: 0.55, green: 0.36, blue: 0.96)
                ]),
                startPoint: CGPoint(x: 22 * scale, y: 50 * scale),
                endPoint: CGPoint(x: 38 * scale, y: 50 * scale)
            ), style: StrokeStyle(lineWidth: 3 * scale))

            // Right chain link
            let rightCircle = Path { path in
                path.addEllipse(in: CGRect(
                    x: (70 - 8) * scale,
                    y: (50 - 8) * scale,
                    width: 16 * scale,
                    height: 16 * scale
                ))
            }
            context.stroke(rightCircle, with: .linearGradient(
                Gradient(colors: [
                    Color(red: 0.38, green: 0.65, blue: 0.98),
                    Color(red: 0.55, green: 0.36, blue: 0.96)
                ]),
                startPoint: CGPoint(x: 62 * scale, y: 50 * scale),
                endPoint: CGPoint(x: 78 * scale, y: 50 * scale)
            ), style: StrokeStyle(lineWidth: 3 * scale))

            // Bottom left chain link
            let bottomLeftCircle = Path { path in
                path.addEllipse(in: CGRect(
                    x: (35 - 8) * scale,
                    y: (75 - 8) * scale,
                    width: 16 * scale,
                    height: 16 * scale
                ))
            }
            context.stroke(bottomLeftCircle, with: .linearGradient(
                Gradient(colors: [
                    Color(red: 0.38, green: 0.65, blue: 0.98),
                    Color(red: 0.55, green: 0.36, blue: 0.96)
                ]),
                startPoint: CGPoint(x: 27 * scale, y: 75 * scale),
                endPoint: CGPoint(x: 43 * scale, y: 75 * scale)
            ), style: StrokeStyle(lineWidth: 3 * scale))

            // Bottom right chain link
            let bottomRightCircle = Path { path in
                path.addEllipse(in: CGRect(
                    x: (65 - 8) * scale,
                    y: (75 - 8) * scale,
                    width: 16 * scale,
                    height: 16 * scale
                ))
            }
            context.stroke(bottomRightCircle, with: .linearGradient(
                Gradient(colors: [
                    Color(red: 0.38, green: 0.65, blue: 0.98),
                    Color(red: 0.55, green: 0.36, blue: 0.96)
                ]),
                startPoint: CGPoint(x: 57 * scale, y: 75 * scale),
                endPoint: CGPoint(x: 73 * scale, y: 75 * scale)
            ), style: StrokeStyle(lineWidth: 3 * scale))
        }
        .frame(width: size, height: size)
    }
}

#Preview {
    ZenithChainLogo(size: 80)
}
