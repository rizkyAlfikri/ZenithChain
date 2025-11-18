import SwiftUI

struct SplashScreen: View {
    @State private var isActive = false
    @State private var orbOpacity: Double = 0.15
    @State private var dotOffset: [CGFloat] = [0, 0, 0]

    var body: some View {
        if isActive {
            HomeScreen()
        } else {
            ZStack {
                // Gradient Background
                LinearGradient(
                    colors: [
                        Color(hex: "0F172A"), // Slate-900
                        Color(hex: "1E293B"), // Slate-800
                        Color(hex: "334155")  // Slate-700
                    ],
                    startPoint: .topLeading,
                    endPoint: .bottomTrailing
                )
                .ignoresSafeArea()

                // Animated Gradient Orbs
                Circle()
                    .fill(Color.gradientBlue.opacity(orbOpacity))
                    .frame(width: 300, height: 300)
                    .blur(radius: 60)
                    .offset(x: -100, y: -200)

                Circle()
                    .fill(Color.gradientPurple.opacity(orbOpacity))
                    .frame(width: 250, height: 250)
                    .blur(radius: 50)
                    .offset(x: 100, y: 100)

                Circle()
                    .fill(Color.gradientCyan.opacity(orbOpacity))
                    .frame(width: 200, height: 200)
                    .blur(radius: 40)
                    .offset(x: -50, y: 200)

                // Content
                VStack(spacing: 20) {
                    // Logo with glow effect
                    ZStack {
                        Circle()
                            .fill(Color.gradientBlue.opacity(0.3))
                            .frame(width: 140, height: 140)
                            .blur(radius: 20)

                        // ZenithChain logo
                        ZenithChainLogo(size: 120)
                    }

                    // App Name
                    Text("ZenithChain")
                        .font(.system(size: 40, weight: .bold))
                        .foregroundColor(.white)

                    Spacer().frame(height: 100)

                    // Loading Dots
                    HStack(spacing: 12) {
                        ForEach(0..<3) { index in
                            Circle()
                                .fill(dotColor(for: index))
                                .frame(width: 10, height: 10)
                                .offset(y: dotOffset[index])
                        }
                    }

                    // Version
                    Text("version".localized)
                        .font(.system(size: 14))
                        .foregroundColor(.white.opacity(0.6))
                        .padding(.top, 8)
                }
            }
            .onAppear {
                startAnimations()
                navigateToHome()
            }
        }
    }

    private func dotColor(for index: Int) -> Color {
        switch index {
        case 0: return .gradientBlue
        case 1: return .gradientPurple
        case 2: return .gradientCyan
        default: return .blue
        }
    }

    private func startAnimations() {
        // Pulsing orb animation
        withAnimation(.easeInOut(duration: 2.0).repeatForever(autoreverses: true)) {
            orbOpacity = 0.3
        }

        // Bouncing dots animation
        for index in 0..<3 {
            let delay = Double(index) * 0.15
            withAnimation(
                .easeInOut(duration: 0.6)
                    .repeatForever(autoreverses: true)
                    .delay(delay)
            ) {
                dotOffset[index] = -15
            }
        }
    }

    private func navigateToHome() {
        DispatchQueue.main.asyncAfter(deadline: .now() + 2.0) {
            withAnimation {
                isActive = true
            }
        }
    }
}

#Preview {
    SplashScreen()
}
