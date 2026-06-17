/* Extra screens: Splash, Settings, Export/Share, Empty State */

function Logo({ size = 64 }) {
  return (
    <div style={{ width: size, height: size, borderRadius: size * 0.28, background: "var(--accent)", color: "var(--accent-fg)", display: "flex", alignItems: "center", justifyContent: "center", boxShadow: "0 14px 34px color-mix(in srgb, var(--accent) 45%, transparent)" }}>
      <Icon name="users" size={size * 0.5} stroke={2.2} />
    </div>
  );
}

function SplashScreen() {
  return (
    <div className="screen" style={{ height: 760, background: "linear-gradient(165deg, var(--app-warm), var(--app-screen) 65%)", alignItems: "center", justifyContent: "center" }}>
      <StatusBar />
      <div style={{ flex: 1, display: "flex", flexDirection: "column", alignItems: "center", justifyContent: "center", gap: 22, width: "100%", position: "relative" }}>
        {/* floating accents */}
        <div style={{ position: "absolute", top: "26%", left: "20%", color: "var(--accent)", opacity: .5, animation: "floaty 3.4s ease-in-out infinite" }}><Icon name="sparkle" size={20} /></div>
        <div style={{ position: "absolute", top: "62%", right: "22%", color: "var(--accent)", opacity: .35, animation: "floaty 4s ease-in-out infinite", animationDelay: ".6s" }}><Icon name="sparkle" size={14} /></div>
        <div className="anim-pop" style={{ animationDelay: ".05s" }}><Logo size={92} /></div>
        <div className="anim-rise" style={{ textAlign: "center", animationDelay: ".25s" }}>
          <div style={{ fontFamily: "var(--font-display)", fontWeight: 800, fontSize: 34, letterSpacing: "-.01em" }}>Roster</div>
          <div style={{ fontSize: 13.5, color: "var(--app-text-2)", marginTop: 6, fontWeight: 500 }}>Your team, organized.</div>
        </div>
      </div>
      <div className="anim-fade" style={{ paddingBottom: 56, display: "flex", flexDirection: "column", alignItems: "center", gap: 14, animationDelay: ".5s" }}>
        <div style={{ width: 28, height: 28, borderRadius: "50%", border: "3px solid var(--app-border)", borderTopColor: "var(--accent)", animation: "spin .9s linear infinite" }} />
        <div style={{ fontSize: 11, color: "var(--app-text-3)", fontWeight: 600, letterSpacing: ".04em" }}>Kotlin Multiplatform · Android · iOS</div>
      </div>
    </div>
  );
}

function SettingRow({ icon, label, sub, right, danger }) {
  return (
    <div style={{ display: "flex", alignItems: "center", gap: 13, padding: "13px 16px" }}>
      <div style={{ width: 36, height: 36, borderRadius: 10, background: danger ? "color-mix(in srgb, #FF6F61 13%, transparent)" : "var(--app-surface)", color: danger ? "#FF6F61" : "var(--app-text-2)", display: "flex", alignItems: "center", justifyContent: "center", flex: "none" }}>
        <Icon name={icon} size={18} />
      </div>
      <div style={{ flex: 1, minWidth: 0 }}>
        <div style={{ fontSize: 14, fontWeight: 600, color: danger ? "#FF6F61" : "var(--app-text)" }}>{label}</div>
        {sub && <div style={{ fontSize: 11.5, color: "var(--app-text-3)", marginTop: 2 }}>{sub}</div>}
      </div>
      {right}
    </div>
  );
}

function SettingsScreen() {
  const Group = ({ title, children }) => (
    <div style={{ marginBottom: 18 }}>
      <div className="sec-label" style={{ padding: "0 4px 8px" }}>{title}</div>
      <div className="card" style={{ padding: 0, overflow: "hidden" }}>{children}</div>
    </div>
  );
  const Hr = () => <hr className="divider" style={{ marginLeft: 65 }} />;
  return (
    <div className="screen" style={{ height: 880 }}>
      <StatusBar />
      <TopBar title="Settings" big />
      <div className="screen-body noscroll anim-fade" style={{ overflow: "hidden", padding: "8px 16px 16px" }}>
        <Group title="Appearance">
          <SettingRow icon="moon" label="Dark mode" sub="Persisted via DataStore" right={<Switch on={false} />} />
          <Hr />
          <SettingRow icon="sun" label="Theme" sub="Follow system" right={<Icon name="chevronR" size={18} color="var(--app-text-3)" />} />
        </Group>
        <Group title="Data & Algorithms">
          <SettingRow icon="trophy" label="Top earners count" sub="Default N for min-heap"
            right={<div style={{ display: "flex", alignItems: "center", gap: 10 }}>
              <button className="btn" style={{ width: 28, height: 28, borderRadius: 8, background: "var(--app-surface)", color: "var(--app-text)" }}><Icon name="minus" size={15} /></button>
              <span className="num" style={{ fontWeight: 700, fontSize: 15, minWidth: 14, textAlign: "center" }}>5</span>
              <button className="btn" style={{ width: 28, height: 28, borderRadius: 8, background: "var(--accent)", color: "var(--accent-fg)" }}><Icon name="plus" size={15} /></button>
            </div>} />
          <Hr />
          <SettingRow icon="chart" label="Currency" sub="Salary display" right={<span style={{ fontSize: 13, fontWeight: 700, color: "var(--app-text-2)" }}>₹ INR</span>} />
          <Hr />
          <SettingRow icon="clock" label="Recently viewed limit" right={<span className="num" style={{ fontSize: 14, fontWeight: 700, color: "var(--app-text-2)" }}>10</span>} />
        </Group>
        <Group title="Data">
          <SettingRow icon="share" label="Export employees" sub="PDF or CSV" right={<Icon name="chevronR" size={18} color="var(--app-text-3)" />} />
          <Hr />
          <SettingRow icon="trash" label="Clear all data" sub="Wipe local database" danger right={<Icon name="chevronR" size={18} color="#FF6F61" />} />
        </Group>
        <div style={{ textAlign: "center", fontSize: 11.5, color: "var(--app-text-3)", marginTop: 4 }}>Roster v1.0.0 · build 4 · KMP</div>
      </div>
      <BottomNav active="settings" />
    </div>
  );
}

function ExportScreen() {
  const shareTargets = [
    { label: "Mail", icon: "mail", c: "#3B82F6" },
    { label: "Drive", icon: "upload", c: "#10B981" },
    { label: "Slack", icon: "users", c: "#8B5CF6" },
    { label: "More", icon: "more", c: "#9DA3AF" },
  ];
  return (
    <div className="screen" style={{ height: 820 }}>
      <StatusBar />
      <TopBar title="Export & Share" onBack />
      <div className="screen-body noscroll anim-fade" style={{ overflow: "hidden", padding: "8px 16px 16px" }}>
        {/* Document preview */}
        <div style={{ display: "flex", justifyContent: "center", margin: "6px 0 22px" }}>
          <div style={{ width: 150, height: 188, background: "var(--app-card)", borderRadius: 12, boxShadow: "var(--app-shadow)", border: "1px solid var(--app-border)", padding: 16, position: "relative", overflow: "hidden" }}>
            <div style={{ width: 32, height: 32, borderRadius: 8, background: "var(--accent)", color: "var(--accent-fg)", display: "flex", alignItems: "center", justifyContent: "center", marginBottom: 12 }}><Icon name="users" size={18} /></div>
            <div style={{ height: 7, width: "70%", background: "var(--app-text)", opacity: .8, borderRadius: 3, marginBottom: 6 }} />
            <div style={{ height: 5, width: "90%", background: "var(--app-border)", borderRadius: 3, marginBottom: 12 }} />
            {[...Array(5)].map((_, i) => (
              <div key={i} style={{ display: "flex", gap: 6, alignItems: "center", marginBottom: 7 }}>
                <div style={{ width: 12, height: 12, borderRadius: "50%", background: avColor(i + 1) }} />
                <div style={{ height: 5, flex: 1, background: "var(--app-border)", borderRadius: 3 }} />
              </div>
            ))}
            <div style={{ position: "absolute", bottom: 10, right: 12, fontSize: 9, fontWeight: 700, color: "#FF6F61" }}>PDF</div>
          </div>
        </div>

        <div className="sec-label" style={{ marginBottom: 9 }}>Format</div>
        <div style={{ display: "flex", gap: 10, marginBottom: 20 }}>
          {[{ l: "PDF", s: "14 profiles", on: true }, { l: "CSV", s: "Spreadsheet", on: false }].map(f => (
            <div key={f.l} style={{ flex: 1, padding: "14px", borderRadius: 14, border: `1.5px solid ${f.on ? "var(--accent)" : "var(--app-border)"}`, background: f.on ? "var(--accent-soft)" : "var(--app-card)", display: "flex", flexDirection: "column", gap: 3 }}>
              <span style={{ fontWeight: 700, fontSize: 15, color: f.on ? "var(--accent-fg)" : "var(--app-text)" }}>{f.l}</span>
              <span style={{ fontSize: 11.5, color: "var(--app-text-2)" }}>{f.s}</span>
            </div>
          ))}
        </div>

        <div className="sec-label" style={{ marginBottom: 12 }}>Share to</div>
        <div style={{ display: "flex", justifyContent: "space-between", marginBottom: 24, padding: "0 4px" }}>
          {shareTargets.map(s => (
            <div key={s.label} style={{ display: "flex", flexDirection: "column", alignItems: "center", gap: 8 }}>
              <div style={{ width: 54, height: 54, borderRadius: 16, background: `color-mix(in srgb, ${s.c} 14%, transparent)`, color: s.c, display: "flex", alignItems: "center", justifyContent: "center" }}><Icon name={s.icon} size={24} /></div>
              <span style={{ fontSize: 11.5, color: "var(--app-text-2)", fontWeight: 600 }}>{s.label}</span>
            </div>
          ))}
        </div>

        <button className="btn btn-primary" style={{ width: "100%" }}><Icon name="download" size={20} /> Export PDF</button>
      </div>
    </div>
  );
}

function EmptyStateScreen() {
  return (
    <div className="screen" style={{ height: 760 }}>
      <StatusBar />
      <TopBar title="Employees" subtitle="0 people" big right={<><IconBtn name="filter" /><IconBtn name="sort" /></>} />
      <div className="screen-body" style={{ display: "flex", flexDirection: "column", alignItems: "center", justifyContent: "center", textAlign: "center", padding: "0 40px", gap: 8 }}>
        <div className="anim-pop" style={{ position: "relative", width: 132, height: 132, marginBottom: 8 }}>
          <div style={{ position: "absolute", inset: 0, borderRadius: "50%", background: "var(--accent-soft)" }} />
          <div style={{ position: "absolute", inset: 0, display: "flex", alignItems: "center", justifyContent: "center", color: "var(--accent)" }}><Icon name="inbox" size={56} stroke={1.6} /></div>
          <div style={{ position: "absolute", top: 6, right: 10, color: "var(--accent)", opacity: .6, animation: "floaty 3s ease-in-out infinite" }}><Icon name="sparkle" size={18} /></div>
          <div style={{ position: "absolute", bottom: 4, left: 2, color: "var(--accent)", opacity: .4, animation: "floaty 3.6s ease-in-out infinite", animationDelay: ".5s" }}><Icon name="sparkle" size={13} /></div>
        </div>
        <div className="anim-rise" style={{ fontFamily: "var(--font-display)", fontWeight: 700, fontSize: 20, animationDelay: ".1s" }}>No employees yet</div>
        <div className="anim-rise" style={{ fontSize: 13.5, color: "var(--app-text-2)", lineHeight: 1.5, animationDelay: ".18s", maxWidth: 250 }}>Add your first team member to start building your roster.</div>
        <button className="btn btn-primary anim-rise" style={{ marginTop: 18, animationDelay: ".26s", paddingInline: 30 }}><Icon name="plus" size={20} /> Add Employee</button>
      </div>
      <div className="fab"><Icon name="plus" size={26} stroke={2.4} /></div>
      <BottomNav active="list" />
    </div>
  );
}

Object.assign(window, { SplashScreen, SettingsScreen, ExportScreen, EmptyStateScreen, Logo, SettingRow });
