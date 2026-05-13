---
name: AI Learning Copilot
colors:
  surface: '#faf8ff'
  surface-dim: '#d9d9e5'
  surface-bright: '#faf8ff'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f3f3fe'
  surface-container: '#ededf9'
  surface-container-high: '#e7e7f3'
  surface-container-highest: '#e1e2ed'
  on-surface: '#191b23'
  on-surface-variant: '#434655'
  inverse-surface: '#2e3039'
  inverse-on-surface: '#f0f0fb'
  outline: '#737686'
  outline-variant: '#c3c6d7'
  surface-tint: '#0053db'
  primary: '#004ac6'
  on-primary: '#ffffff'
  primary-container: '#2563eb'
  on-primary-container: '#eeefff'
  inverse-primary: '#b4c5ff'
  secondary: '#006591'
  on-secondary: '#ffffff'
  secondary-container: '#39b8fd'
  on-secondary-container: '#004666'
  tertiary: '#943700'
  on-tertiary: '#ffffff'
  tertiary-container: '#bc4800'
  on-tertiary-container: '#ffede6'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#dbe1ff'
  primary-fixed-dim: '#b4c5ff'
  on-primary-fixed: '#00174b'
  on-primary-fixed-variant: '#003ea8'
  secondary-fixed: '#c9e6ff'
  secondary-fixed-dim: '#89ceff'
  on-secondary-fixed: '#001e2f'
  on-secondary-fixed-variant: '#004c6e'
  tertiary-fixed: '#ffdbcd'
  tertiary-fixed-dim: '#ffb596'
  on-tertiary-fixed: '#360f00'
  on-tertiary-fixed-variant: '#7d2d00'
  background: '#faf8ff'
  on-background: '#191b23'
  surface-variant: '#e1e2ed'
typography:
  headline-lg:
    fontFamily: Manrope
    fontSize: 30px
    fontWeight: '700'
    lineHeight: 38px
    letterSpacing: -0.02em
  headline-md:
    fontFamily: Manrope
    fontSize: 24px
    fontWeight: '600'
    lineHeight: 32px
    letterSpacing: -0.01em
  title-lg:
    fontFamily: Inter
    fontSize: 20px
    fontWeight: '600'
    lineHeight: 28px
  body-lg:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  body-md:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
  label-sm:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '500'
    lineHeight: 16px
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  unit: 4px
  margin-mobile: 16px
  margin-tablet: 24px
  gutter: 12px
  card-padding: 20px
---

## Brand & Style
The design system is engineered to foster an environment of "focused intelligence." It balances the rigorous standards of Android's Material 3 with the clean, information-first density of Notion-style layouts. The goal is to reduce cognitive load for students while maintaining a high-fidelity, professional atmosphere.

The aesthetic leans into **Minimalism** with a touch of **Glassmorphism** for utility layers. It avoids childish "gamification" in favor of a sophisticated "Copilot" experience, making the user feel empowered rather than monitored. Motion should be subtle and functional, prioritizing clarity and feedback over decorative flourishes.

## Colors
The palette is rooted in a professional "Tech Blue" to instill confidence. **Smart Cyan** is used sparingly for AI-driven highlights and interactive focus states, distinguishing human-led actions from AI suggestions. 

The background uses a slightly off-white blue-gray (#F8FAFC) to reduce eye strain during long study sessions. Surface colors for cards are pure white (#FFFFFF) to create a clear "lift" from the background. Semantic colors are saturated but compliant with WCAG AA accessibility standards to ensure critical feedback is legible.

## Typography
This design system utilizes **Manrope** for headlines to provide a modern, balanced, and premium feel. Its geometric nature scales beautifully for large titles. For body text and functional labels, **Inter** is employed for its exceptional legibility on mobile screens and its neutral, utilitarian character.

Hierarchy is enforced through weight and color rather than just size. Primary information uses `#0F172A`, while supportive metadata uses `#64748B`. Large headlines (Headline LG) are reserved for dashboard summaries and module titles.

## Layout & Spacing
The layout follows a **Fluid Grid** model optimized for the 8dp Android grid system. Mobile layouts utilize a 4-column grid with 16px side margins. Tablet layouts transition to an 8-column grid with 24px margins.

Spacing follows a strict power-of-two scale (4, 8, 16, 24, 32, 48, 64). Internal card padding is generous (20px) to mirror the "Notion" aesthetic, ensuring that content has room to breathe and that interactive elements are easy to tap. Vertical rhythm is maintained by using 24px spacing between distinct content modules.

## Elevation & Depth
Depth is achieved through **Ambient Shadows** and **Tonal Layering**. 

1.  **Level 0 (Background):** #F8FAFC.
2.  **Level 1 (Cards/Notion-style blocks):** White background with a subtle 1px border (#E2E8F0) and a soft, diffused shadow: `0px 4px 12px rgba(37, 99, 235, 0.04)`.
3.  **Level 2 (Modals/Popovers):** Higher elevation with a more pronounced shadow: `0px 12px 32px rgba(15, 23, 42, 0.08)`.

Glassmorphism is applied to the Bottom Navigation Bar and Top App Bar, using a `blur(20px)` effect with 80% opacity white to maintain context of the content scrolling beneath.

## Shapes
The shape language is "Friendly Professional." In line with the request, the primary containers (cards) use a **24dp (radius_lg)** corner radius to create a soft, modern educational feel. 

Interactive elements like buttons and input fields use **16dp (radius_md)** to maintain consistency with Material 3 components. Small utility elements like tags and chips use **8dp (radius_sm)** or a full pill-shape depending on the density of the information.

## Components

### Interactive Cards
Cards are the primary container. Inspired by Notion, they feature a 1px border and a subtle shadow. Cards can be "Interactive" (with a slight scale-down effect on press) or "Static" (for information display). They include a header area for an icon (using Smart Cyan) and a title.

### Advanced Data Visualization
Charts use the Primary and Secondary palette. Progress rings use a thick stroke with a rounded cap. Bar charts use the 8dp corner radius on the top of the bars. All charts include a "Glass" overlay for tooltips to maintain the high-fidelity feel.

### Navigation Bars
*   **Top Bar:** Centered title, transparent background with blur, and 24dp padding for icon buttons.
*   **Bottom Bar:** Floating-style appearance or grounded with a blur. Active states use a subtle Tech Blue tint on the icon and a small 4dp dot indicator beneath.

### Buttons & Inputs
*   **Primary Button:** Solid Tech Blue with white text, 16dp rounded corners, and a slight shadow.
*   **Secondary Button:** Ghost style with a 1.5px Tech Blue border.
*   **Inputs:** Filled style with #F1F5F9 background, transitioning to a Smart Cyan border on focus.

### AI Copilot Specifics
*   **AI Suggestion Chips:** Use a gradient stroke (Tech Blue to Smart Cyan) to differentiate from standard system chips.
*   **Learning Progress Tracker:** A multi-layered horizontal bar indicating "Completed," "In Progress," and "AI Predicted Speed."