/* Bottom sheets & dialogs — Top-N, Image Picker, Filter, Sort, Delete, Undo */

function Backdrop({ title = "Employees", h }) {
  return (
    <>
      <StatusBar />
      <TopBar title={title} subtitle="14 people · 12 active" big right={<><IconBtn name="filter" badge={2} /><IconBtn name="sort" /></>} />
      <div style={{ padding: "4px 16px 10px" }}><SearchBar value="" /></div>
      <div style={{ padding: "4px 16px", display: "flex", flexDirection: "column", gap: 11, filter: "saturate(.9)", opacity: .9 }}>
        {EMPLOYEES.slice(0, 4).map(e => <EmployeeCard key={e.id} emp={e} />)}
      </div>
    </>
  );
}

function SheetShell({ children, title, action, h = 760, backdropTitle, pad = 18 }) {
  return (
    <div className="screen" style={{ height: h }}>
      <Backdrop title={backdropTitle} />
      <Scrim>
        <div className="sheet-rise" style={{ background: "var(--app-card)", borderRadius: "24px 24px 14px 14px", boxShadow: "0 -8px 30px rgba(0,0,0,.2)", paddingBottom: 22 }}>
          <SheetHandle />
          <div style={{ padding: `4px ${pad}px 0`, display: "flex", alignItems: "center", justifyContent: "space-between", marginBottom: 16 }}>
            <span style={{ fontFamily: "var(--font-display)", fontWeight: 700, fontSize: 18 }}>{title}</span>
            {action}
          </div>
          <div style={{ padding: `0 ${pad}px` }}>{children}</div>
        </div>
      </Scrim>
    </div>
  );
}

function TopNSheet() {
  const N = 5;
  return (
    <SheetShell title="Top Earners Settings" h={760}
      action={<span style={{ fontSize: 10.5, fontWeight: 700, color: "var(--accent-fg)", background: "var(--accent-soft)", padding: "5px 10px", borderRadius: 999, fontFamily: "var(--font-numeric)" }}>min-heap</span>}>
      <div style={{ textAlign: "center", marginBottom: 6 }}>
        <div style={{ fontSize: 12.5, color: "var(--app-text-2)" }}>Number of top earners to show</div>
      </div>
      <div style={{ display: "flex", alignItems: "center", justifyContent: "center", gap: 26, margin: "14px 0 20px" }}>
        <button className="btn" style={{ width: 48, height: 48, borderRadius: 14, background: "var(--app-surface)", color: "var(--app-text)" }}><Icon name="minus" size={22} /></button>
        <span className="num" style={{ fontSize: 48, fontWeight: 700, minWidth: 60, textAlign: "center" }}>{N}</span>
        <button className="btn" style={{ width: 48, height: 48, borderRadius: 14, background: "var(--accent)", color: "var(--accent-fg)" }}><Icon name="plus" size={22} /></button>
      </div>
      {/* track */}
      <div style={{ margin: "0 6px 8px" }}>
        <div style={{ height: 6, borderRadius: 999, background: "var(--app-surface)", position: "relative" }}>
          <div style={{ position: "absolute", left: 0, top: 0, bottom: 0, width: `${(N / 10) * 100}%`, background: "var(--accent)", borderRadius: 999 }} />
          <div style={{ position: "absolute", left: `calc(${(N / 10) * 100}% - 9px)`, top: -6, width: 18, height: 18, borderRadius: "50%", background: "#fff", border: "3px solid var(--accent)", boxShadow: "0 2px 6px rgba(0,0,0,.2)" }} />
        </div>
        <div style={{ display: "flex", justifyContent: "space-between", fontSize: 10.5, color: "var(--app-text-3)", marginTop: 8, fontFamily: "var(--font-numeric)" }}><span>1</span><span>10</span></div>
      </div>
      <div style={{ fontSize: 11.5, color: "var(--app-text-3)", textAlign: "center", margin: "10px 0 18px" }}>Reactively recomputes via combine() · O(n log N)</div>
      <button className="btn btn-primary" style={{ width: "100%" }}>Apply</button>
    </SheetShell>
  );
}

function ImagePickerSheet() {
  const Opt = ({ icon, label, sub }) => (
    <div style={{ flex: 1, display: "flex", flexDirection: "column", alignItems: "center", gap: 12, padding: "24px 12px", borderRadius: 18, background: "var(--app-surface)", border: "1px solid var(--app-border)" }}>
      <div style={{ width: 58, height: 58, borderRadius: 18, background: "var(--accent-soft)", color: "var(--accent-fg)", display: "flex", alignItems: "center", justifyContent: "center" }}><Icon name={icon} size={28} /></div>
      <div style={{ textAlign: "center" }}>
        <div style={{ fontWeight: 700, fontSize: 14 }}>{label}</div>
        <div style={{ fontSize: 11, color: "var(--app-text-3)", marginTop: 3 }}>{sub}</div>
      </div>
    </div>
  );
  return (
    <SheetShell title="Add Profile Photo" h={720} backdropTitle="Add Employee">
      <div style={{ display: "flex", gap: 12, marginBottom: 16 }}>
        <Opt icon="camera" label="Take Photo" sub="Camera" />
        <Opt icon="image" label="Gallery" sub="Choose existing" />
      </div>
      <div style={{ display: "flex", alignItems: "center", gap: 9, padding: "11px 14px", background: "var(--app-warm)", borderRadius: 12, fontSize: 11.5, color: "var(--color-brand-gold-text)", marginBottom: 16 }}>
        <Icon name="bell" size={16} />
        <span style={{ fontWeight: 500 }}>Runtime permission requested on first use</span>
      </div>
      <button className="btn btn-secondary" style={{ width: "100%" }}>Cancel</button>
    </SheetShell>
  );
}

function FilterSheet() {
  const Section = ({ label, children }) => (
    <div style={{ marginBottom: 18 }}>
      <div className="sec-label" style={{ marginBottom: 10 }}>{label}</div>
      <div style={{ display: "flex", gap: 8, flexWrap: "wrap" }}>{children}</div>
    </div>
  );
  return (
    <SheetShell title="Filters" h={820}
      action={<span style={{ fontSize: 12.5, fontWeight: 700, color: "#FF6F61" }}>Clear all</span>}>
      <Section label="Department">
        {DEPARTMENTS.slice(0, 6).map((d, i) => <span key={d.key} className={"chip" + (i < 2 ? " is-selected" : "")}>{i < 2 && <Icon name="check" size={12} />}{d.key}</span>)}
      </Section>
      <Section label="Status">
        <span className="chip is-selected"><Icon name="check" size={12} />Active</span>
        <span className="chip">Inactive</span>
      </Section>
      <Section label="Employment Type">
        {EMPLOYMENT_TYPES.map((t, i) => <span key={t} className={"chip" + (i === 0 ? " is-selected" : "")}>{i === 0 && <Icon name="check" size={12} />}{t}</span>)}
      </Section>
      <button className="btn btn-primary" style={{ width: "100%", marginTop: 4 }}>Show 8 results</button>
    </SheetShell>
  );
}

function SortSheet() {
  const opts = [
    { l: "Name · A–Z", on: false }, { l: "Name · Z–A", on: false },
    { l: "Date · Newest first", on: true }, { l: "Date · Oldest first", on: false },
    { l: "Salary · High to Low", on: false }, { l: "Salary · Low to High", on: false },
  ];
  return (
    <SheetShell title="Sort by" h={820} pad={0}>
      <div>
        {opts.map((o, i) => (
          <div key={o.l} style={{ display: "flex", alignItems: "center", justifyContent: "space-between", padding: "15px 18px", borderTop: i ? "1px solid var(--app-divider)" : "none", background: o.on ? "var(--accent-soft)" : "transparent" }}>
            <span style={{ fontSize: 14.5, fontWeight: o.on ? 700 : 500, color: o.on ? "var(--accent-fg)" : "var(--app-text)" }}>{o.l}</span>
            <span style={{ width: 22, height: 22, borderRadius: "50%", border: `2px solid ${o.on ? "var(--accent)" : "var(--app-text-3)"}`, display: "flex", alignItems: "center", justifyContent: "center" }}>
              {o.on && <span style={{ width: 10, height: 10, borderRadius: "50%", background: "var(--accent)" }} />}
            </span>
          </div>
        ))}
      </div>
      <div style={{ padding: "16px 18px 0" }}><button className="btn btn-primary" style={{ width: "100%" }}>Apply</button></div>
    </SheetShell>
  );
}

function DeleteDialog() {
  return (
    <div className="screen" style={{ height: 760 }}>
      <Backdrop />
      <Scrim>
        <div style={{ position: "absolute", inset: 0, display: "flex", alignItems: "center", justifyContent: "center", padding: 28 }}>
          <div className="anim-pop" style={{ width: "100%", background: "var(--app-card)", borderRadius: 22, padding: 24, textAlign: "center", boxShadow: "var(--app-shadow)" }}>
            <div style={{ width: 60, height: 60, borderRadius: "50%", background: "color-mix(in srgb, #FF6F61 14%, transparent)", color: "#FF6F61", display: "flex", alignItems: "center", justifyContent: "center", margin: "0 auto 16px" }}><Icon name="trash" size={26} /></div>
            <div style={{ fontFamily: "var(--font-display)", fontWeight: 700, fontSize: 19 }}>Delete employee?</div>
            <div style={{ fontSize: 13.5, color: "var(--app-text-2)", lineHeight: 1.5, margin: "8px 0 22px" }}>Remove <b style={{ color: "var(--app-text)" }}>Raj Patel</b> from the roster. You can undo this for 5 seconds.</div>
            <div style={{ display: "flex", gap: 11 }}>
              <button className="btn btn-secondary" style={{ flex: 1, height: 48 }}>Cancel</button>
              <button className="btn btn-danger" style={{ flex: 1, height: 48 }}>Delete</button>
            </div>
          </div>
        </div>
      </Scrim>
    </div>
  );
}

function UndoSnackbar() {
  return (
    <div className="screen" style={{ height: 760 }}>
      <Backdrop />
      <div style={{ position: "absolute", left: 16, right: 16, bottom: 24, zIndex: 25 }} className="sheet-rise">
        <div style={{ background: "var(--app-statusbar)", color: "var(--app-card)", borderRadius: 14, padding: "14px 16px", display: "flex", alignItems: "center", gap: 12, boxShadow: "0 8px 24px rgba(0,0,0,.3)" }}>
          <div style={{ position: "relative", width: 26, height: 26, flex: "none" }}>
            <svg width="26" height="26" viewBox="0 0 26 26" style={{ transform: "rotate(-90deg)" }}>
              <circle cx="13" cy="13" r="11" fill="none" style={{ stroke: "rgba(255,255,255,.25)" }} strokeWidth="2.5" />
              <circle cx="13" cy="13" r="11" fill="none" style={{ stroke: "var(--accent)" }} strokeWidth="2.5" strokeLinecap="round" strokeDasharray="69" strokeDashoffset="20" />
            </svg>
            <span className="num" style={{ position: "absolute", inset: 0, display: "flex", alignItems: "center", justifyContent: "center", fontSize: 11, fontWeight: 700, color: "var(--app-card)" }}>3</span>
          </div>
          <span style={{ flex: 1, fontSize: 13.5, fontWeight: 500, color: "var(--app-card)" }}>Raj Patel deleted</span>
          <span style={{ fontSize: 13.5, fontWeight: 700, color: "var(--accent)", letterSpacing: ".02em" }}>UNDO</span>
        </div>
      </div>
    </div>
  );
}

Object.assign(window, { TopNSheet, ImagePickerSheet, FilterSheet, SortSheet, DeleteDialog, UndoSnackbar });
