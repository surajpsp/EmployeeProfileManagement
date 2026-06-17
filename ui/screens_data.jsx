/* Top Earners, Department Summary, Recently Viewed */

function Medal({ rank }) {
  const palettes = {
    1: ["#FFD24A", "#F2930D", "#7A4A00"],
    2: ["#E2E6EC", "#AEB6C2", "#5A6270"],
    3: ["#F0B27A", "#C77B3B", "#7A3E12"],
  };
  const p = palettes[rank];
  if (!p) return (
    <div style={{ width: 34, height: 34, borderRadius: "50%", background: "var(--app-surface)", color: "var(--app-text-2)", display: "flex", alignItems: "center", justifyContent: "center", fontFamily: "var(--font-numeric)", fontWeight: 700, fontSize: 14, flex: "none" }}>{rank}</div>
  );
  return (
    <div style={{ width: 34, height: 34, borderRadius: "50%", background: `linear-gradient(145deg, ${p[0]}, ${p[1]})`, color: "#fff", display: "flex", alignItems: "center", justifyContent: "center", flex: "none", boxShadow: `0 4px 10px color-mix(in srgb, ${p[1]} 45%, transparent)`, border: "2px solid #fff" }}>
      <Icon name="trophy" size={17} />
    </div>
  );
}

function TopEarnersScreen() {
  const N = 5;
  const list = topEarners(N);
  return (
    <div className="screen" style={{ height: 880 }}>
      <StatusBar />
      <TopBar title="Top Earners" onBack
        right={<span style={{ fontSize: 10.5, fontWeight: 700, color: "var(--accent-fg)", background: "var(--accent-soft)", padding: "5px 10px", borderRadius: 999, fontFamily: "var(--font-numeric)" }}>O(n log N)</span>} />

      {/* N stepper */}
      <div style={{ padding: "4px 16px 14px" }}>
        <div className="card" style={{ padding: "14px 18px", display: "flex", alignItems: "center", justifyContent: "space-between" }}>
          <div>
            <div style={{ fontSize: 13.5, fontWeight: 700 }}>Showing top {N}</div>
            <div style={{ fontSize: 11.5, color: "var(--app-text-3)", marginTop: 2 }}>Min-heap recomputes live</div>
          </div>
          <div style={{ display: "flex", alignItems: "center", gap: 14 }}>
            <button className="btn" style={{ width: 36, height: 36, borderRadius: 11, background: "var(--app-surface)", color: "var(--app-text)" }}><Icon name="minus" size={18} /></button>
            <span className="num" style={{ fontSize: 22, fontWeight: 700, minWidth: 22, textAlign: "center" }}>{N}</span>
            <button className="btn" style={{ width: 36, height: 36, borderRadius: 11, background: "var(--accent)", color: "var(--accent-fg)" }}><Icon name="plus" size={18} /></button>
          </div>
        </div>
      </div>

      <div className="screen-body noscroll" style={{ overflow: "hidden", padding: "0 16px" }}>
        <div className="stagger" style={{ display: "flex", flexDirection: "column", gap: 11 }}>
          {list.map((emp, i) => {
            const top3 = i < 3;
            return (
              <div key={emp.id} className="card" style={{ padding: 14, display: "flex", alignItems: "center", gap: 13, border: top3 ? `1.5px solid ${["#F2930D","#AEB6C2","#C77B3B"][i]}` : "1px solid var(--app-border)" }}>
                <Medal rank={i + 1} />
                <Avatar emp={emp} size={46} />
                <div style={{ flex: 1, minWidth: 0 }}>
                  <div style={{ fontFamily: "var(--font-display)", fontWeight: 600, fontSize: 15 }}>{emp.name}</div>
                  <div style={{ marginTop: 5 }}><DeptBadge dept={emp.dept} small /></div>
                </div>
                <div style={{ textAlign: "right" }}>
                  <div className="num" style={{ fontWeight: 700, fontSize: 16, color: top3 ? "var(--app-text)" : "var(--app-text)" }}>{shortINR(emp.salary)}</div>
                  <div style={{ fontSize: 10.5, color: "var(--app-text-3)", marginTop: 2 }}>per year</div>
                </div>
              </div>
            );
          })}
        </div>
        <div style={{ textAlign: "center", fontSize: 11, color: "var(--app-text-3)", marginTop: 16 }}>
          Computed from {EMPLOYEES.length} employees · O(N) space
        </div>
      </div>
      <BottomNav active="top" />
    </div>
  );
}

function DeptSummaryScreen() {
  const data = deptSummary();
  const max = Math.max(...data.map(d => d.count));
  return (
    <div className="screen" style={{ height: 880 }}>
      <StatusBar />
      <TopBar title="Departments" subtitle={`${data.length} departments · ${EMPLOYEES.length} people`} big right={<IconBtn name="share" />} />

      <div className="screen-body noscroll" style={{ overflow: "hidden", padding: "8px 16px 16px" }}>
        {/* Chart */}
        <div className="card" style={{ padding: "18px 16px 14px", marginBottom: 14 }}>
          <div className="sec-label" style={{ marginBottom: 16 }}>Headcount per department</div>
          <div style={{ display: "flex", alignItems: "flex-end", gap: 10, height: 150 }}>
            {data.map((d, i) => (
              <div key={d.key} style={{ flex: 1, display: "flex", flexDirection: "column", alignItems: "center", gap: 8, height: "100%", justifyContent: "flex-end" }}>
                <span className="num" style={{ fontSize: 13, fontWeight: 700, color: d.color }}>{d.count}</span>
                <div style={{
                  width: "100%", maxWidth: 30, borderRadius: "7px 7px 3px 3px",
                  height: `${(d.count / max) * 108}px`,
                  background: `linear-gradient(180deg, ${d.color}, color-mix(in srgb, ${d.color} 60%, transparent))`,
                  transformOrigin: "bottom", animation: "grow-up .7s cubic-bezier(.2,.8,.3,1) both",
                  animationDelay: `${i * 0.08}s`,
                }} />
                <span style={{ fontSize: 9.5, fontWeight: 700, color: "var(--app-text-2)", whiteSpace: "nowrap" }}>{d.key.slice(0, 4)}</span>
              </div>
            ))}
          </div>
        </div>

        {/* Table */}
        <div className="card" style={{ padding: "4px 0", overflow: "hidden" }}>
          <div style={{ display: "grid", gridTemplateColumns: "1.6fr .7fr .7fr 1.1fr", padding: "11px 16px", fontSize: 10.5, fontWeight: 700, color: "var(--app-text-3)", letterSpacing: ".04em", textTransform: "uppercase" }}>
            <span>Department</span><span style={{ textAlign: "center" }}>Total</span><span style={{ textAlign: "center" }}>Active</span><span style={{ textAlign: "right" }}>Avg pay</span>
          </div>
          {data.map((d, i) => (
            <div key={d.key} style={{ display: "grid", gridTemplateColumns: "1.6fr .7fr .7fr 1.1fr", alignItems: "center", padding: "12px 16px", borderTop: "1px solid var(--app-divider)" }}>
              <span style={{ display: "flex", alignItems: "center", gap: 8, fontSize: 13, fontWeight: 600 }}>
                <span style={{ width: 8, height: 8, borderRadius: 2, background: d.color, flex: "none" }} />{d.key}
              </span>
              <span className="num" style={{ textAlign: "center", fontSize: 13.5, fontWeight: 700 }}>{d.count}</span>
              <span className="num" style={{ textAlign: "center", fontSize: 13, color: "var(--online)", fontWeight: 600 }}>{d.active}</span>
              <span className="num" style={{ textAlign: "right", fontSize: 12.5, fontWeight: 600, color: "var(--app-text-2)" }}>{shortINR(d.avg)}</span>
            </div>
          ))}
        </div>
        <div style={{ textAlign: "center", fontSize: 11, color: "var(--app-text-3)", marginTop: 14 }}>Tap a row to filter the list by department</div>
      </div>
      <BottomNav active="dept" />
    </div>
  );
}

function RecentlyViewedScreen() {
  const list = [3, 9, 1, 7, 11, 0, 5, 12].map(i => EMPLOYEES[i]);
  return (
    <div className="screen" style={{ height: 880 }}>
      <StatusBar />
      <TopBar title="Recently Viewed" onBack
        right={<span style={{ fontSize: 12.5, fontWeight: 700, color: "#FF6F61" }}>Clear all</span>} />
      <div style={{ padding: "0 16px 12px" }}>
        <div style={{ display: "flex", alignItems: "center", gap: 9, padding: "11px 14px", background: "var(--app-warm)", borderRadius: 12, fontSize: 12, color: "var(--color-brand-gold-text)" }}>
          <Icon name="clock" size={17} />
          <span style={{ fontWeight: 500 }}>ArrayDeque as stack · max 10 · O(1) push/pop</span>
        </div>
      </div>
      <div className="screen-body noscroll" style={{ overflow: "hidden", padding: "4px 16px 16px" }}>
        <div className="stagger" style={{ display: "flex", flexDirection: "column", gap: 10 }}>
          {list.map((emp, i) => (
            <div key={emp.id} className="card" style={{ padding: 13, display: "flex", alignItems: "center", gap: 12 }}>
              <span className="num" style={{ width: 18, fontSize: 12, fontWeight: 700, color: "var(--app-text-3)" }}>{i + 1}</span>
              <Avatar emp={emp} size={42} dot />
              <div style={{ flex: 1, minWidth: 0 }}>
                <div style={{ fontWeight: 600, fontSize: 14, fontFamily: "var(--font-display)" }}>{emp.name}</div>
                <div style={{ fontSize: 11.5, color: "var(--app-text-2)", marginTop: 2 }}>{emp.title}</div>
              </div>
              <Icon name="chevronR" size={18} color="var(--app-text-3)" />
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

Object.assign(window, { TopEarnersScreen, DeptSummaryScreen, RecentlyViewedScreen, Medal });
