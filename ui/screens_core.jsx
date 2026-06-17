/* Core screens: Employee List, Employee Detail */

function ListScreen() {
  const emps = EMPLOYEES.slice(0, 6);
  const recents = [EMPLOYEES[3], EMPLOYEES[9], EMPLOYEES[1], EMPLOYEES[7], EMPLOYEES[11]];
  return (
    <div className="screen" style={{ height: 880 }}>
      <StatusBar />
      <TopBar title="Employees" subtitle={`${EMPLOYEES.length} people · ${EMPLOYEES.filter(e=>e.active).length} active`} big
        right={<>
          <IconBtn name="filter" badge={2} />
          <IconBtn name="sort" />
        </>} />
      <div style={{ padding: "4px 16px 10px" }}>
        <SearchBar value="" />
      </div>

      {/* Recently viewed strip */}
      <div style={{ padding: "0 0 6px" }}>
        <div style={{ display: "flex", alignItems: "center", justifyContent: "space-between", padding: "0 16px 8px" }}>
          <span className="sec-label">Recently viewed</span>
          <span style={{ fontSize: 11, color: "var(--accent)", fontWeight: 700 }}>Clear all</span>
        </div>
        <div className="noscroll" style={{ display: "flex", gap: 10, overflow: "hidden", padding: "0 16px" }}>
          {recents.map(e => (
            <div key={e.id} style={{ display: "flex", flexDirection: "column", alignItems: "center", gap: 6, width: 56, flex: "none" }}>
              <Avatar emp={e} size={48} ring />
              <span style={{ fontSize: 10.5, color: "var(--app-text-2)", fontWeight: 600, whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis", maxWidth: 56 }}>{e.name.split(" ")[0]}</span>
            </div>
          ))}
        </div>
      </div>

      <div className="screen-body noscroll" style={{ overflow: "hidden", padding: "8px 16px 16px" }}>
        <div className="stagger" style={{ display: "flex", flexDirection: "column", gap: 11 }}>
          {emps.map(e => <EmployeeCard key={e.id} emp={e} />)}
        </div>
      </div>

      <div className="fab"><Icon name="plus" size={26} stroke={2.4} /></div>
      <BottomNav active="list" />
    </div>
  );
}

function DetailScreen() {
  const emp = EMPLOYEES[3]; // Maya Sharma
  const c = avColor(emp.id);
  const Row = ({ icon, label, value, link }) => (
    <div style={{ display: "flex", alignItems: "center", gap: 13, padding: "11px 0" }}>
      <div style={{ width: 38, height: 38, borderRadius: 11, background: "var(--app-surface)", display: "flex", alignItems: "center", justifyContent: "center", color: "var(--app-text-2)", flex: "none" }}>
        <Icon name={icon} size={18} />
      </div>
      <div style={{ flex: 1, minWidth: 0 }}>
        <div style={{ fontSize: 11, color: "var(--app-text-3)", fontWeight: 600 }}>{label}</div>
        <div style={{ fontSize: 14, color: link ? "var(--accent)" : "var(--app-text)", fontWeight: link ? 600 : 500, marginTop: 2, whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }}>{value}</div>
      </div>
      {link && <Icon name="chevronR" size={17} color="var(--app-text-3)" />}
    </div>
  );
  return (
    <div className="screen" style={{ height: 880 }}>
      <StatusBar />
      <TopBar title="Profile" onBack right={<IconBtn name="more" />} />
      <div className="screen-body noscroll anim-fade" style={{ overflow: "hidden", padding: "4px 16px 16px" }}>
        {/* Header */}
        <div style={{ display: "flex", flexDirection: "column", alignItems: "center", textAlign: "center", padding: "10px 0 18px" }}>
          <div className="anim-pop" style={{ position: "relative" }}>
            <div className="avatar" style={{ width: 104, height: 104, fontSize: 38, background: c, boxShadow: `0 12px 28px color-mix(in srgb, ${c} 45%, transparent)` }}>{initials(emp.name)}</div>
            <span style={{ position: "absolute", right: 4, bottom: 6, width: 22, height: 22, borderRadius: "50%", background: "var(--online)", border: "3px solid var(--app-screen)" }} />
          </div>
          <div style={{ fontFamily: "var(--font-display)", fontWeight: 700, fontSize: 23, marginTop: 14 }}>{emp.name}</div>
          <div style={{ fontSize: 13.5, color: "var(--app-text-2)", marginTop: 3 }}>{emp.title}</div>
          <div style={{ display: "flex", gap: 8, marginTop: 12 }}>
            <DeptBadge dept={emp.dept} />
            <span style={{ display: "inline-flex", alignItems: "center", gap: 5, fontSize: 11.5, fontWeight: 700, color: "var(--online)", background: "color-mix(in srgb, var(--online) 13%, transparent)", padding: "4px 10px", borderRadius: 999 }}>
              <span className="dot dot-online" /> Active
            </span>
          </div>
        </div>

        {/* Contact */}
        <div className="card" style={{ padding: "6px 16px", marginBottom: 12 }}>
          <Row icon="mail" label="Email" value={emp.email} link />
          <hr className="divider" />
          <Row icon="phone" label="Phone" value={emp.phone} link />
        </div>

        {/* Employment */}
        <div className="card" style={{ padding: "6px 16px", marginBottom: 12 }}>
          <Row icon="briefcase" label="Employment type" value={emp.type} />
          <hr className="divider" />
          <Row icon="calendar" label="Joining date" value={fmtDate(emp.joined)} />
          <hr className="divider" />
          <Row icon="chart" label="Annual salary" value={formatINR(emp.salary)} />
        </div>

        {/* Address + skills */}
        <div className="card" style={{ padding: 16, marginBottom: 12 }}>
          <div style={{ fontSize: 11, color: "var(--app-text-3)", fontWeight: 700, letterSpacing: ".05em", textTransform: "uppercase", marginBottom: 8 }}>Address</div>
          <div style={{ fontSize: 13.5, color: "var(--app-text)", lineHeight: 1.5, marginBottom: 14 }}>{emp.address}</div>
          <div style={{ fontSize: 11, color: "var(--app-text-3)", fontWeight: 700, letterSpacing: ".05em", textTransform: "uppercase", marginBottom: 9 }}>Skills</div>
          <div style={{ display: "flex", gap: 7, flexWrap: "wrap" }}>
            {emp.skills.map(s => <span key={s} className="chip is-selected">{s}</span>)}
          </div>
        </div>

        {/* Document */}
        <div className="card" style={{ padding: 14, display: "flex", alignItems: "center", gap: 12 }}>
          <div style={{ width: 42, height: 42, borderRadius: 11, background: "color-mix(in srgb, #FF6F61 14%, transparent)", color: "#FF6F61", display: "flex", alignItems: "center", justifyContent: "center", flex: "none" }}>
            <Icon name="file" size={20} />
          </div>
          <div style={{ flex: 1, minWidth: 0 }}>
            <div style={{ fontSize: 13.5, fontWeight: 600, whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }}>Maya_Sharma_Resume.pdf</div>
            <div style={{ fontSize: 11.5, color: "var(--app-text-3)" }}>PDF · 2.4 MB</div>
          </div>
          <span style={{ fontSize: 12.5, fontWeight: 700, color: "var(--accent)", padding: "8px 14px", borderRadius: 999, background: "var(--accent-soft)" }}>Open</span>
        </div>
      </div>

      <div className="fab" style={{ bottom: 26 }}><Icon name="edit" size={22} /></div>
    </div>
  );
}

Object.assign(window, { ListScreen, DetailScreen });
