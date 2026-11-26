// Switch the X home timeline to "Following" each time /home is entered.
// After switching once, the user can still click "For you" manually.
(() => {
  let pending = false;
  let lastPath = null;

  function onRouteChange() {
    const path = location.pathname;
    if (path === lastPath) return;
    lastPath = path;
    pending = path === "/home";
  }

  function trySwitch() {
    if (!pending) return;
    const tabs = document.querySelectorAll(
      '[data-testid="primaryColumn"] [role="tablist"] [role="tab"]'
    );
    // Tab order on /home is: For you, Following, then any pinned lists.
    // Index-based so it works in any UI language.
    const following = tabs[1];
    if (!following) return;
    pending = false;
    if (following.getAttribute("aria-selected") !== "true") following.click();
  }

  new MutationObserver(() => {
    onRouteChange();
    trySwitch();
  }).observe(document.documentElement, { childList: true, subtree: true });

  onRouteChange();
  trySwitch();
})();
