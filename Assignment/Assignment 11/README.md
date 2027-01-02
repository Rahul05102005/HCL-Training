# Assignment 11 — HTML5, CSS3, and Bootstrap 5

## Objective

Build a modern, responsive student profile and registration page using semantic HTML5, organized CSS3, and Bootstrap 5. The sample profile is fictional, and the registration form demonstrates browser-side validation only.

## Technologies

- HTML5 semantic elements and native form constraints
- CSS3 custom properties, box model, Flexbox, Grid, transitions, and media queries
- Bootstrap 5.3.9 CDN for the responsive navbar, layout grid, cards, buttons, and form controls
- A small JavaScript file for matching passwords and displaying a local demo confirmation

The official Bootstrap 5.3.9 compiled CSS and JavaScript bundle are included in `assets/vendor/`, so components work without a network connection. Google Fonts is an optional enhancement; the page has system-font fallbacks.

## Features

- Sticky responsive navigation with a keyboard-labeled Bootstrap menu toggle
- Student introduction card, career objective, skill cards, education timeline, projects, and achievements
- Student registration form with all requested fields, explicit labels, native constraints, inline feedback, reset, and password confirmation
- Form submission stays in the browser. It does not save or transmit information.
- Responsive mobile-first design with custom breakpoints, visible focus rings, and reduced-motion support

## Semantic HTML5 structure

`header` contains the site navigation; `main` contains the profile, education, project, and registration sections. Independent profile and project items use `article`. The registration fields are grouped in a `form`, with a `fieldset` and `legend` for gender options. `footer` contains the closing site information. The heading order starts at one `h1` and proceeds through section-level `h2` headings.

## CSS box model

The stylesheet applies `box-sizing: border-box` globally, so an element's declared width includes its padding and border. The profile card and registration panel use content plus padding, border, and margin to establish space. CSS variables keep the shared palette and shadow consistent. The hero and section layouts have responsive maximum widths and gutters rather than fixed desktop dimensions.

## Flexbox and Grid

Flexbox aligns the navbar, profile details, section headings, footer content, and form actions. CSS Grid is used in the hero profile layout, skills panel, and registration split. Bootstrap's responsive grid (`row`, `col-lg-*`, `col-md-*`) organizes sections and form fields. At narrower widths, the profile, registration, and skill layouts stack to fit the available space.

## How Bootstrap 5 is used

Bootstrap 5.3.9 supplies the collapsible navbar behavior, responsive containers and columns, form controls, buttons, and feedback patterns from the local `assets/vendor/` files. `css/style.css` customizes their colors, type, border radius, shadows, spacing, and focus treatment so the result has one visual identity.

## Responsive design and media queries

The viewport meta tag and Bootstrap grid make the layout mobile-first. Custom breakpoints at 992px, 768px, and 480px adjust the hero columns, section spacing, skills, form, and footer. The requested 375px and 1440px widths are represented by saved browser screenshots in `screenshots/` after browser verification.

## Accessibility practices

The site includes a skip link, semantic landmarks, associated form labels, logical headings, an accessible menu button, keyboard-visible focus, high-contrast text, text-based errors, first-invalid-field focus, a polite result announcement, and reduced-motion support. See [ACCESSIBILITY_CHECKLIST.md](documentation/ACCESSIBILITY_CHECKLIST.md).

## Open and test

1. Open `index.html` in a browser, or use VS Code Live Server if installed.
2. Check the page at 375px and 1440px using browser responsive design mode.
3. Submit the form empty to see validation. Enter valid values with matching passwords to see the local success message. Use **Clear form** to reset it.
4. Check the browser console and network panel to confirm Bootstrap assets loaded and no layout overflow occurs.

This is a static frontend assignment. No backend, account creation, storage, or real student data is involved.
