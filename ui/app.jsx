/* App entry — Design canvas of all 16 screens + Tweaks */

const TWEAK_DEFAULTS = /*EDITMODE-BEGIN*/{
  "accent": "#FFC107",
  "dark": false
}/*EDITMODE-END*/;

// readable foreground for a given accent hex
function fgFor(hex) {
  const h = hex.replace("#", "");
  const r = parseInt(h.slice(0, 2), 16) / 255, g = parseInt(h.slice(2, 4), 16) / 255, b = parseInt(h.slice(4, 6), 16) / 255;
  const lin = c => (c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4));
  const L = 0.2126 * lin(r) + 0.7152 * lin(g) + 0.0722 * lin(b);
  return L > 0.55 ? "#191919" : "#FFFFFF";
}

function App() {
  const [t, setTweak] = useTweaks(TWEAK_DEFAULTS);

  React.useEffect(() => {
    const root = document.documentElement;
    root.setAttribute("data-theme", t.dark ? "dark" : "light");
    root.style.setProperty("--accent", t.accent);
    root.style.setProperty("--accent-deep", t.accent);
    root.style.setProperty("--accent-fg", fgFor(t.accent));
  }, [t.dark, t.accent]);

  const ab = { background: "var(--app-screen)", borderRadius: 0 };

  return (
    <>
      <DesignCanvas>
        <DCSection id="required" title="Required Screens" subtitle="7 core screens from the assignment spec">
          <DCArtboard id="list"   label="01 · Employee List"     width={390} height={880}  style={ab}><ListScreen /></DCArtboard>
          <DCArtboard id="add"    label="02 · Add Employee"       width={390} height={1540} style={ab}><FormScreen mode="add" /></DCArtboard>
          <DCArtboard id="edit"   label="03 · Edit Employee"      width={390} height={1500} style={ab}><FormScreen mode="edit" /></DCArtboard>
          <DCArtboard id="detail" label="04 · Employee Detail"    width={390} height={880}  style={ab}><DetailScreen /></DCArtboard>
          <DCArtboard id="top"    label="05 · Top Earners"        width={390} height={880}  style={ab}><TopEarnersScreen /></DCArtboard>
          <DCArtboard id="dept"   label="06 · Department Summary" width={390} height={880}  style={ab}><DeptSummaryScreen /></DCArtboard>
          <DCArtboard id="topn"   label="07 · Top-N Settings"     width={390} height={760}  style={ab}><TopNSheet /></DCArtboard>
        </DCSection>

        <DCSection id="extra" title="Extra Screens" subtitle="5 bonus screens that lift the interview impression">
          <DCArtboard id="splash"   label="08 · Splash"          width={390} height={760} style={ab}><SplashScreen /></DCArtboard>
          <DCArtboard id="recent"   label="09 · Recently Viewed" width={390} height={880} style={ab}><RecentlyViewedScreen /></DCArtboard>
          <DCArtboard id="settings" label="10 · Settings"        width={390} height={880} style={ab}><SettingsScreen /></DCArtboard>
          <DCArtboard id="export"   label="11 · Export & Share"  width={390} height={820} style={ab}><ExportScreen /></DCArtboard>
          <DCArtboard id="empty"    label="12 · Empty State"     width={390} height={760} style={ab}><EmptyStateScreen /></DCArtboard>
        </DCSection>

        <DCSection id="sheets" title="Bottom Sheets & Dialogs" subtitle="4 sheets/dialogs + the undo flow">
          <DCArtboard id="picker" label="13 · Image Picker"      width={390} height={720} style={ab}><ImagePickerSheet /></DCArtboard>
          <DCArtboard id="filter" label="14 · Filter Panel"      width={390} height={820} style={ab}><FilterSheet /></DCArtboard>
          <DCArtboard id="sort"   label="15 · Sort Options"      width={390} height={820} style={ab}><SortSheet /></DCArtboard>
          <DCArtboard id="delete" label="16 · Delete Confirm"    width={390} height={760} style={ab}><DeleteDialog /></DCArtboard>
          <DCArtboard id="undo"   label="+ · Undo Snackbar (5s)" width={390} height={760} style={ab}><UndoSnackbar /></DCArtboard>
        </DCSection>
      </DesignCanvas>

      <TweaksPanel>
        <TweakSection label="Brand accent" />
        <TweakColor label="Accent color" value={t.accent}
          options={["#FFC107", "#FF6F61", "#6C5CE7", "#1F8A5B"]}
          onChange={(v) => setTweak("accent", v)} />
        <TweakSection label="Appearance" />
        <TweakToggle label="Dark mode" value={t.dark} onChange={(v) => setTweak("dark", v)} />
      </TweaksPanel>
    </>
  );
}

ReactDOM.createRoot(document.getElementById("root")).render(<App />);
