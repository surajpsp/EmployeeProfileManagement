/* Shared UI primitives used across screens. */

function Avatar({ emp, size = 44, ring = false, dot = false }) {
  const fs = Math.round(size * 0.38);
  return (
    <div style={{ position: "relative", width: size, height: size, flex: "none" }}>
      <div className="avatar" style={{
        width: size, height: size, fontSize: fs, background: avColor(emp.id),
        boxShadow: ring ? `0 0 0 2.5px var(--app-card), 0 0 0 4.5px ${avColor(emp.id)}` : "none",
      }}>{initials(emp.name)}</div>
      {dot && (
        <span style={{
          position: "absolute", right: -1, bottom: -1, width: size * 0.28, height: size * 0.28,
          minWidth: 10, minHeight: 10, borderRadius: "50%",
          background: emp.active ? "var(--online)" : "var(--app-text-3)",
          border: "2.5px solid var(--app-card)",
        }} />
      )}
    </div>
  );
}

function DeptBadge({ dept, small }) {
  const c = deptColor(dept);
  return (
    <span style={{
      display: "inline-flex", alignItems: "center", gap: 5,
      fontSize: small ? 10.5 : 11.5, fontWeight: 700, fontFamily: "var(--font-body)",
      color: c, background: `color-mix(in srgb, ${c} 13%, transparent)`,
      padding: small ? "3px 8px" : "4px 10px", borderRadius: 999, whiteSpace: "nowrap",
    }}>
      <span style={{ width: 6, height: 6, borderRadius: "50%", background: c }} />
      {dept}
    </span>
  );
}

function TypeChip({ type }) {
  return (
    <span style={{
      fontSize: 11, fontWeight: 600, fontFamily: "var(--font-body)",
      color: "var(--app-text-2)", background: "var(--app-surface)",
      padding: "4px 9px", borderRadius: 7, whiteSpace: "nowrap",
    }}>{type}</span>
  );
}

function TopBar({ title, subtitle, onBack, right, big }) {
  return (
    <div style={{ padding: big ? "8px 18px 6px" : "10px 16px", background: "var(--app-screen)", position: "relative", zIndex: 3 }}>
      <div style={{ display: "flex", alignItems: "center", gap: 12, minHeight: 40 }}>
        {onBack && (
          <button className="btn" style={{ width: 38, height: 38, borderRadius: 12, background: "var(--app-card)", border: "1px solid var(--app-border)", color: "var(--app-text)" }}>
            <Icon name="back" size={20} />
          </button>
        )}
        <div style={{ flex: 1, minWidth: 0 }}>
          <div style={{ fontFamily: "var(--font-display)", fontWeight: 700, fontSize: big ? 26 : 19, color: "var(--app-text)", lineHeight: 1.1 }}>{title}</div>
          {subtitle && <div style={{ fontSize: 12.5, color: "var(--app-text-2)", marginTop: 3 }}>{subtitle}</div>}
        </div>
        {right && <div style={{ display: "flex", alignItems: "center", gap: 8 }}>{right}</div>}
      </div>
    </div>
  );
}

function IconBtn({ name, badge, active, onClick }) {
  return (
    <button onClick={onClick} className="btn" style={{
      position: "relative", width: 40, height: 40, borderRadius: 12,
      background: active ? "var(--accent-soft)" : "var(--app-card)",
      border: `1px solid ${active ? "color-mix(in srgb, var(--accent) 45%, transparent)" : "var(--app-border)"}`,
      color: active ? "var(--accent-fg)" : "var(--app-text)",
    }}>
      <Icon name={name} size={20} />
      {badge != null && (
        <span style={{
          position: "absolute", top: -5, right: -5, minWidth: 18, height: 18, padding: "0 5px",
          borderRadius: 9, background: "#FF6F61", color: "#fff", fontSize: 11, fontWeight: 700,
          fontFamily: "var(--font-numeric)", display: "flex", alignItems: "center", justifyContent: "center",
          border: "2px solid var(--app-screen)",
        }}>{badge}</span>
      )}
    </button>
  );
}

function BottomNav({ active }) {
  const items = [
    { key: "list", label: "Employees", icon: "users" },
    { key: "top", label: "Top Earners", icon: "trophy" },
    { key: "dept", label: "Departments", icon: "chart" },
    { key: "settings", label: "Settings", icon: "settings" },
  ];
  return (
    <div className="bottomnav">
      {items.map(it => (
        <div key={it.key} className={"nav-item" + (active === it.key ? " active" : "")}>
          <Icon name={it.icon} size={23} stroke={active === it.key ? 2.2 : 1.9} />
          <span>{it.label}</span>
        </div>
      ))}
    </div>
  );
}

function SearchBar({ value = "", placeholder = "Search name, email, department" }) {
  return (
    <div style={{ display: "flex", alignItems: "center", gap: 10, background: "var(--app-card)", border: "1px solid var(--app-border)", borderRadius: 14, padding: "12px 14px", boxShadow: "var(--app-shadow-sm)" }}>
      <Icon name="search" size={19} color="var(--app-text-3)" />
      <span style={{ flex: 1, fontSize: 14, color: value ? "var(--app-text)" : "var(--app-text-3)" }}>{value || placeholder}</span>
      {value && <Icon name="close" size={16} color="var(--app-text-3)" />}
    </div>
  );
}

// Employee list card
function EmployeeCard({ emp }) {
  return (
    <div className="card" style={{ padding: 14, display: "flex", gap: 13, alignItems: "center" }}>
      <Avatar emp={emp} size={50} dot />
      <div style={{ flex: 1, minWidth: 0 }}>
        <div style={{ display: "flex", alignItems: "center", gap: 8 }}>
          <span style={{ fontFamily: "var(--font-display)", fontWeight: 600, fontSize: 15.5, color: "var(--app-text)", whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }}>{emp.name}</span>
        </div>
        <div style={{ fontSize: 12, color: "var(--app-text-2)", margin: "2px 0 8px" }}>{emp.title}</div>
        <div style={{ display: "flex", alignItems: "center", gap: 7, flexWrap: "wrap" }}>
          <DeptBadge dept={emp.dept} small />
          <TypeChip type={emp.type} />
        </div>
      </div>
      <div style={{ textAlign: "right", display: "flex", flexDirection: "column", alignItems: "flex-end", gap: 6 }}>
        <span className="num" style={{ fontWeight: 700, fontSize: 14.5, color: "var(--app-text)" }}>{shortINR(emp.salary)}</span>
        <span style={{ fontSize: 10.5, color: "var(--app-text-3)" }}>{fmtDate(emp.joined).slice(3)}</span>
      </div>
    </div>
  );
}

// Field row for forms (static representation of a Compose field)
function Field({ label, required, children, error, ok, hint }) {
  return (
    <div>
      {label && <div className="field-label">{label}{required && <span className="req">*</span>}</div>}
      {children}
      {error && <div className="field-error"><Icon name="close" size={13} /> {error}</div>}
      {ok && <div className="field-error field-ok"><Icon name="check" size={13} /> {ok}</div>}
      {hint && !error && !ok && <div style={{ fontSize: 11, color: "var(--app-text-3)", marginTop: 6 }}>{hint}</div>}
    </div>
  );
}

function TextField({ value, placeholder, focus, error, multiline, prefix, suffix }) {
  return (
    <div className={"input" + (focus ? " is-focus" : "") + (error ? " is-error" : "")}
      style={{ display: "flex", alignItems: multiline ? "flex-start" : "center", gap: 8, minHeight: multiline ? 86 : "auto", padding: multiline ? "12px 14px" : undefined }}>
      {prefix && <span style={{ color: "var(--app-text-2)", fontWeight: 600 }}>{prefix}</span>}
      <span style={{ flex: 1, color: value ? "var(--app-text)" : "var(--app-text-3)", fontSize: 14, lineHeight: 1.5 }}>{value || placeholder}</span>
      {suffix}
    </div>
  );
}

function Switch({ on }) {
  return (
    <div style={{
      width: 46, height: 28, borderRadius: 999, padding: 3,
      background: on ? "var(--accent)" : "var(--app-border)",
      display: "flex", justifyContent: on ? "flex-end" : "flex-start", transition: "all .2s ease",
    }}>
      <div style={{ width: 22, height: 22, borderRadius: "50%", background: "#fff", boxShadow: "0 1px 3px rgba(0,0,0,.3)" }} />
    </div>
  );
}

function Scrim({ children, onClick }) {
  return (
    <div className="scrim-fade" onClick={onClick} style={{
      position: "absolute", inset: 0, background: "rgba(10,12,16,.45)", backdropFilter: "blur(1px)",
      zIndex: 20, display: "flex", flexDirection: "column", justifyContent: "flex-end",
    }}>{children}</div>
  );
}

function SheetHandle() {
  return <div style={{ width: 40, height: 4.5, borderRadius: 9, background: "var(--app-border)", margin: "10px auto 4px" }} />;
}

Object.assign(window, {
  Avatar, DeptBadge, TypeChip, TopBar, IconBtn, BottomNav, SearchBar,
  EmployeeCard, Field, TextField, Switch, Scrim, SheetHandle,
});
