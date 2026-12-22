# SPEC — „Drück mich“ Google Play Store Trailer

```text
GOAL:    A German Play Store visitor immediately recognizes the nostalgic schoolyard game
         „Drück mich“, sees a real round play out cleanly on a phone and how fast custom
         rounds are created, and taps Install.

OUTPUT:  HyperFrames, 1920 x 1080, 30 fps (16:9 Landscape, Google Play Store / YouTube)

TIME:    30.00 s x 30 fps = 900 frames; 110 BPM (1 beat = 0.5455 s / 16.36 frames; 1 bar = 2.1818 s)
         Beat-aligned scene cuts: 0.00, 3.28, 6.56, 14.74, 19.65, 25.65, 30.00 s

LOOK:    Ground: Warm school-notebook graph paper #FAF9F6 with 48 px square grid lines
         (#D6E2F0 at 1.5 px) and a vertical pink margin line (#EA79A2 at x = 132 px, 2.5 px).
         Scene 5 shifts paper tint to cool notebook sheet #EFF4FA with #CBD8EC grid.
         Ink: Primary #1A202C, Secondary #4A5568.
         Accents (harmonized directly with live Android 14 Material You capture + Color.kt):
           Primary Indigo #4A5D93 (Hero button, active highlights, Step 1 Boy)
           Coral Pink     #DB2777 (Margin accent, Step 1 Girl, emotional highlight word)
           Mint Teal      #0D9488 (Step 2 action highlight)
           Warm Amber     #D97706 (Step 3 / payoff accent)
         Display face: Outfit (800/900), 68-88 px, tracking -0.025em, line-height 1.06.
         Body/Subline face: Inter (500/700), 30-38 px, tracking -0.01em, line-height 1.3.
         Medium: Crisp modern school notebook + flat 2D Android phone frame (no 3D tilt),
         phone height 886 px (82% of 1080p frame), width 426 px (exact 9:19.5 ratio + 14 px
         bezel in #1B2333, 44 px corner radius), grounded shadow 0 28px 64px rgba(26,32,44,0.18).

OBJECTS: 1) The 4 exact Drück mich symbols from SymbolGraphics.kt (Kreis, Rechteck, Quadrat,
            Smiley), drawn as crisp vector strokes (stroke-width 8, round cap).
         2) Portrait Android smartphone framing real 720x1560 30fps emulator recordings
            (assets/clip_gameplay.mp4 and assets/clip_editor.mp4) with clean 12:00 status bar.
         3) Official app launcher icon (assets/app-icon.png from mipmap-xxxhdpi/ic_launcher.png).
         4) Clean Google Play CTA button with multi-color Play triangle SVG glyph.

MOTION:  Arrive slow, leave clean:
           Enter:  power4.out / expo.out (0.35-0.55 s)
           Move:   power2.inOut (0.40-0.55 s)
           Exit:   power3.in (0.20-0.30 s)
           Spring: back.out(1.4) ONLY on icon/symbol pop scale (never on opacity/color)
         Titles land dead still (never drift or breathe while read); vary entrances across scenes:
           S1: word-by-word blur(6px)->0 (0.14 s, stagger 0.07 s)
           S2: clean clip-path wipe up per line (0.35 s, power4.out)
           S3: blur-swap on left rail synced to real taps in video
           S4: punch-in scale 1.0->1.14 on phone + bold stamp reveal on left
           S5: horizontal whip-in from right as phone flips to left column
           S6: spring pop on real app icon + wipe wordmark + CTA pill hold 2.6 s

SHOTS:   S1 (0.00-3.28 s | f0-98)    Notebook hook: 4 classic symbols draw on (pathLength=100)
                                     + "Kennst du noch aus der Schule?" -> circle fills #4A5D93
                                     and morphs right to hand off into S2 phone button.
                                     SFX: sfx-pop on symbol pops.
         S2 (3.28-6.56 s | f98-197)  Reveal: Phone arrives right (82% height) with HomeScreen
                                     (clip_gameplay.mp4 0.00-3.28 s). Headline left:
                                     "Jetzt als App für Freunde". Real tap hits Hero button at
                                     t_global ~6.05 s -> match cut into S3. SFX: sfx-click.
         S3 (6.56-14.74 s | f197-442) Real 3-step gameplay (clip_gameplay.mp4 3.28-11.46 s):
                                     Step 1 "Junge oder Mädchen?" -> Step 2 "Tätigkeit wählen"
                                     -> Step 3 "Zahl & Symbol". Left column updates live step
                                     indicator + short headline on each real tap. SFX: sfx-click/pop.
         S4 (14.74-19.65 s | f442-589) Payoff (Beat 27): ResultRevealDialog pops open inside
                                     clip_gameplay.mp4 ("Pizza ausgeben mit Lena"). Camera
                                     punches in 1.14x on phone; left displays "Überraschung
                                     garantiert!" + 4 symbol stamps. SFX: sfx-reveal chime.
                                     Exits via horizontal whip to S5.
         S5 (19.65-25.65 s | f589-769) Editor (layout flip: phone LEFT, copy RIGHT on #EFF4FA
                                     sheet): clip_editor.mp4 plays at 1.45x showing real typing
                                     of "WG-Party", 4 actions & Weiter -> Namen für Kreis.
                                     Headline: "Mach dein eigenes draus" / "Eigene Tätigkeiten & Namen".
                                     SFX: sfx-whoosh on entry.
         S6 (25.65-30.00 s | f769-900) End card: Centered official app-icon.png (168 px) springs
                                     in, "Drück mich" wordmark wipes in, CTA "Kostenlos bei
                                     Google Play" lands by 27.3 s and holds dead still 2.7 s.
                                     Music fades out cleanly 28.2-30.0 s.

BANNED:  - Black or dark navy void ground with small floating elements
         - Glow, bloom, neon, lens flares, floating decorative particles
         - 3D tilted phone mockups or tiny phone (< 60% height)
         - Corner-docked logo during gameplay scenes
         - Three-card feature grids or dimmed screenshot backgrounds
         - Titles drifting, breathing, or sliding after landing
         - Identical fade+slide-up entrance repeated across scenes
         - Any paid HyperFrames / HeyGen credit generation calls

QA:      Inspect contact sheets via `hyperframes snapshot --review` plus seam checks at:
         0.1s (thumbnail/frame 0), 1.8s, 3.18s/3.48s (S1->S2), 5.8s, 6.46s/6.76s (S2->S3),
         8.5s, 11.2s, 13.8s, 14.64s/14.94s (S3->S4), 17.0s, 19.55s/19.85s (S4->S5),
         22.5s, 25.55s/25.85s (S5->S6), 28.5s (End Card hold).
```
