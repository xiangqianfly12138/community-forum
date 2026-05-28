// Ensure global is defined for libraries expecting Node-style global in browser
if (typeof window !== 'undefined' && typeof window.global === 'undefined') {
  window.global = window
}

