# Accessibility Checklist

## Implemented

- [x] Page language, UTF-8 character set, and responsive viewport metadata are declared.
- [x] A skip link moves keyboard and assistive technology users to the main content.
- [x] Semantic `header`, `nav`, `main`, `section`, `article`, `form`, and `footer` elements describe page structure.
- [x] One clear page heading is followed by section headings in order.
- [x] Navigation and form fields work with native keyboard controls; the Bootstrap menu button has an accessible name and expanded state.
- [x] Every form control has an associated visible label. Related gender radios are grouped in a `fieldset` with a `legend`.
- [x] Required fields use HTML validation. Invalid feedback is connected to controls, and submission focuses the first invalid control.
- [x] Password confirmation is checked in the browser and no form values are stored or transmitted.
- [x] Decorative profile initials and symbols are hidden from assistive technology with `aria-hidden`; there is no meaningful photo that needs alternative text.
- [x] Text and controls use high-contrast colors, visible keyboard focus rings, and labels in addition to color.
- [x] The registration status message uses a polite live region.
- [x] Reduced-motion preferences are respected in CSS.
- [x] Navigation landmarks and links use descriptive names.

## Review before submission

- [ ] Use a screen reader and keyboard-only navigation to check the page in the browser used for the demonstration.
- [ ] Confirm contrast with a dedicated contrast checker if colors or content are changed.
- [ ] Replace fictional student details with approved demo information only; do not use real passwords or sensitive student data.

The page is an educational frontend example, not a production account-registration system.
