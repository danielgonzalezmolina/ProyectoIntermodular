# Improve Login Screen UI/UX

The current login screen is functional but very basic. This plan aims to enhance the visual appeal and user experience by aligning it with the "GameVault" theme, adding iconography, and improving layout and field styling.

## User Review Required

- **Visual Direction**: The new design uses a dark background with teal accents (consistent with the existing theme).
- **Iconography**: Using `Icons.Default.Casino` as a primary logo element to represent "GameVault".

## Proposed Changes

### [UI Components]

Enhance the `LoginScreen` with a more professional and themed look.

#### [LoginScreen.kt](file:///C:/Users/DANDARE/StudioProjects/ProyectoIntermodular/app/src/main/java/com/dandare/proyectointermodular/ui/screen/LoginScreen.kt)

- Add a logo section at the top (Casino icon).
- Style `TextFields` as `OutlinedTextFields` with consistent rounding.
- Improve the primary action button styling.
- Add "forgot password" placeholder or just improve the "register" toggle.
- Add visual indicators for field types (email/password icons).
- Add error handling styling.

```kotlin
// Concept for the Header
Surface(
    modifier = Modifier.size(120.dp),
    shape = CircleShape,
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
) {
    Box(contentAlignment = Alignment.Center) {
        Icon(
            imageVector = Icons.Default.Casino,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )
    }
}
```

## Verification Plan

### Manual Verification
- Deploy the app and navigate to the Login screen.
- Verify that the layout is centered and visually balanced.
- Test the toggle between Login and Register states.
- Ensure error messages are clearly visible and styled.
- Check that the loading indicator appears correctly during authentication.
- Verify accessibility (contrast and tap targets).
