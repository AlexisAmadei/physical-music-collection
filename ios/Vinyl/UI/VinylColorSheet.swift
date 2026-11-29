import SwiftUI

/// The "Vinyle couleur" row of the Draft form: a swatch of the wax and its summary ("Noir", "Rouge",
/// "Marbré · Rouge et blanc"). Tapping it opens the `VinylColorSheet`. Mirrors the Android `VinylColorRow`.
/// Shown on vinyl Drafts only.
struct VinylColorRow: View {
    let draft: Draft
    let language: Language
    let onTap: () -> Void

    var body: some View {
        let summary = draft.vinylColorSummary(in: language)
        Button(action: onTap) {
            HStack(spacing: 12) {
                Text("Vinyle couleur").foregroundStyle(Palette.ink)
                Spacer(minLength: 8)
                swatch.frame(width: 24, height: 24)
                Text(verbatim: summary)
                    .foregroundStyle(Palette.muted)
                    .lineLimit(1)
                Image(systemName: "chevron.right")
                    .font(.footnote.weight(.semibold))
                    .foregroundStyle(Palette.line)
            }
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(Text("Vinyle couleur"))
        .accessibilityValue(Text(verbatim: summary))
        .accessibilityAddTraits(.isButton)
    }

    @ViewBuilder private var swatch: some View {
        if let color = draft.shownVinylColor {
            FinishSwatch(finish: draft.shownFinish, color: color, second: draft.shownSecondColor, seed: draft.waxSeed)
        } else {
            Circle()
                .fill(VinylColor.black.color)
                .overlay { Circle().strokeBorder(Palette.line, lineWidth: 1) }
                .accessibilityHidden(true)
        }
    }
}

/// The Vinyl color, Finish and Second color of a Draft, with the Disc drawn on top as it will look out of its sleeve.
/// Works on a copy: OK hands it back, swiping the sheet away drops the changes. Mirrors the Android `VinylColorSheet`.
struct VinylColorSheet: View {
    let language: Language
    let onDone: (Draft) -> Void

    @State private var draft: Draft
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    init(draft: Draft, language: Language, onDone: @escaping (Draft) -> Void) {
        _draft = State(initialValue: draft)
        self.language = language
        self.onDone = onDone
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                Text("Vinyle couleur")
                    .textStyle(Typography.title)
                    .foregroundStyle(Palette.ink)
                // One slow turn every 8 s; still when Reduce Motion is on.
                TimelineView(.animation(paused: reduceMotion)) { timeline in
                    let spin = reduceMotion ? 0 : (timeline.date.timeIntervalSinceReferenceDate * 45)
                        .truncatingRemainder(dividingBy: 360)
                    VinylView(wax: VinylWax(draft), coverURL: draft.coverURL, spin: spin)
                }
                .frame(maxWidth: .infinity)
                    .padding(.vertical, 8)
                VinylColorField(draft: $draft, language: language)
                FinishField(draft: $draft, language: language)
                Button { onDone(draft) } label: {
                    Text("OK")
                        .textStyle(Typography.body)
                        .fontWeight(.medium)
                        .foregroundStyle(.white)
                        .padding(.horizontal, 24)
                        .frame(height: 48)
                        .background(Palette.ink, in: .capsule)
                }
                .buttonStyle(.plain)
                .frame(maxWidth: .infinity, alignment: .trailing)
            }
            .padding(.horizontal, 20)
            .padding(.vertical, 24)
        }
        .presentationDetents([.large])
        .presentationBackground(Palette.surface)
        .presentationDragIndicator(.visible)
    }
}

#Preview {
    VinylColorSheet(draft: Draft(format: .vinyl, vinylColor: .red, finish: .marble), language: Language()) { _ in }
}
