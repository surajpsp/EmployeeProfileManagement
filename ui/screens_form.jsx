/* Add / Edit Employee form (shared composable). mode = "add" | "edit" */

function RadioRow({ options, value }) {
  return (
    <div style={{ display: "flex", gap: 8 }}>
      {options.map(o => {
        const on = o === value;
        return (
          <div key={o} style={{
            flex: 1, display: "flex", alignItems: "center", justifyContent: "center", gap: 7,
            padding: "11px 6px", borderRadius: 12, fontSize: 12.5, fontWeight: 600, cursor: "pointer",
            border: `1.5px solid ${on ? "var(--accent)" : "var(--app-border)"}`,
            background: on ? "var(--accent-soft)" : "var(--app-card)",
            color: on ? "var(--accent-fg)" : "var(--app-text-2)",
          }}>
            <span style={{ width: 16, height: 16, borderRadius: "50%", border: `2px solid ${on ? "var(--accent)" : "var(--app-text-3)"}`, display: "flex", alignItems: "center", justifyContent: "center", flex: "none" }}>
              {on && <span style={{ width: 7, height: 7, borderRadius: "50%", background: "var(--accent)" }} />}
            </span>
            {o}
          </div>
        );
      })}
    </div>
  );
}

function Dropdown({ value, placeholder, open }) {
  return (
    <div className={"input" + (open ? " is-focus" : "")} style={{ display: "flex", alignItems: "center", justifyContent: "space-between" }}>
      <span style={{ color: value ? "var(--app-text)" : "var(--app-text-3)", fontSize: 14 }}>{value || placeholder}</span>
      <Icon name="chevronD" size={18} color="var(--app-text-2)" />
    </div>
  );
}

function FormScreen({ mode }) {
  const edit = mode === "edit";
  const e = EMPLOYEES[3]; // Maya for edit
  return (
    <div className="screen" style={{ height: edit ? 1500 : 1540 }}>
      <StatusBar />
      <TopBar title={edit ? "Edit Employee" : "Add Employee"} onBack
        right={<span style={{ fontSize: 12.5, color: "var(--app-text-3)", fontWeight: 600 }}>{edit ? "Editing #4" : "New"}</span>} />

      <div className="screen-body noscroll" style={{ overflow: "hidden", padding: "8px 18px 18px" }}>
        {/* Profile image */}
        <div style={{ display: "flex", justifyContent: "center", margin: "4px 0 22px" }}>
          <div style={{ position: "relative" }}>
            {edit ? (
              <div className="avatar" style={{ width: 92, height: 92, fontSize: 34, background: avColor(e.id) }}>{initials(e.name)}</div>
            ) : (
              <div style={{ width: 92, height: 92, borderRadius: "50%", background: "var(--app-surface)", border: "2px dashed var(--app-border)", display: "flex", alignItems: "center", justifyContent: "center", color: "var(--app-text-3)" }}>
                <Icon name="users" size={34} />
              </div>
            )}
            <div style={{ position: "absolute", right: -2, bottom: -2, width: 32, height: 32, borderRadius: "50%", background: "var(--accent)", color: "var(--accent-fg)", display: "flex", alignItems: "center", justifyContent: "center", border: "3px solid var(--app-screen)" }}>
              <Icon name="camera" size={16} />
            </div>
          </div>
        </div>

        <div style={{ display: "flex", flexDirection: "column", gap: 17 }}>
          <Field label="Full Name" required ok={edit ? null : "Looks good"}>
            <TextField value={edit ? e.name : "Ava Thompson"} focus={!edit} />
          </Field>

          <Field label="Email" required error={edit ? null : "An employee with this email already exists"}>
            <TextField value={edit ? e.email : "raj.patel@nimbus.co"} error={!edit} />
          </Field>

          <Field label="Phone" required hint="Stored normalized: digits only, +91 / leading 0 stripped">
            <TextField value={edit ? e.phone : "+91 98200 11234"} prefix={null} />
          </Field>

          <Field label="Address" required>
            <TextField multiline value={edit ? e.address : "12 Residency Road,\nBengaluru, Karnataka 560025"} />
          </Field>

          <Field label="Gender" required>
            <RadioRow options={["Male", "Female", "Other"]} value={edit ? "Female" : "Female"} />
          </Field>

          <Field label="Department" required>
            <Dropdown value={edit ? e.dept : "Engineering"} placeholder="Select department" />
          </Field>

          <Field label="Skills" required hint="Choose at least one">
            <div style={{ display: "flex", gap: 7, flexWrap: "wrap" }}>
              {SKILLS.slice(0, 7).map(s => {
                const sel = (edit ? e.skills : ["Compose", "Kotlin"]).includes(s);
                return <span key={s} className={"chip" + (sel ? " is-selected" : "")}>{sel && <Icon name="check" size={12} />}{s}</span>;
              })}
            </div>
          </Field>

          <div style={{ display: "flex", gap: 12 }}>
            <div style={{ flex: 1 }}>
              <Field label="Employment Type" required>
                <Dropdown value={edit ? e.type : "Full-Time"} placeholder="Select" />
              </Field>
            </div>
            <div style={{ width: 120 }}>
              <Field label="Active">
                <div style={{ height: 49, display: "flex", alignItems: "center", gap: 10, padding: "0 14px", border: "1.5px solid var(--app-border)", borderRadius: 12, background: "var(--app-card)" }}>
                  <Switch on={edit ? e.active : true} />
                  <span style={{ fontSize: 13, color: "var(--app-text-2)", fontWeight: 600 }}>On</span>
                </div>
              </Field>
            </div>
          </div>

          <div style={{ display: "flex", gap: 12 }}>
            <div style={{ flex: 1 }}>
              <Field label="Joining Date" required>
                <TextField value={edit ? fmtDate(e.joined) : "Select date"} suffix={<Icon name="calendar" size={18} color="var(--app-text-2)" />} />
              </Field>
            </div>
            <div style={{ flex: 1 }}>
              <Field label="Salary (annual)" required>
                <TextField value={edit ? "2850000" : "0"} prefix="₹" />
              </Field>
            </div>
          </div>

          <Field label="Resume / Document" required={false} hint="PDF, DOC, DOCX · max 5 MB">
            {edit || true ? (
              <div style={{ display: "flex", alignItems: "center", gap: 11, padding: "12px 14px", border: "1.5px solid var(--app-border)", borderRadius: 12, background: "var(--app-card)" }}>
                <div style={{ width: 38, height: 38, borderRadius: 10, background: "color-mix(in srgb, #FF6F61 14%, transparent)", color: "#FF6F61", display: "flex", alignItems: "center", justifyContent: "center", flex: "none" }}>
                  <Icon name="file" size={18} />
                </div>
                <div style={{ flex: 1, minWidth: 0 }}>
                  <div style={{ fontSize: 13, fontWeight: 600, whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }}>{edit ? "Maya_Sharma_Resume.pdf" : "resume_ava.pdf"}</div>
                  <div style={{ fontSize: 11, color: "var(--app-text-3)" }}>{edit ? "2.4 MB" : "1.1 MB"}</div>
                </div>
                <div style={{ width: 30, height: 30, borderRadius: "50%", background: "var(--app-surface)", display: "flex", alignItems: "center", justifyContent: "center", color: "var(--app-text-2)" }}>
                  <Icon name="close" size={15} />
                </div>
              </div>
            ) : null}
          </Field>
        </div>
      </div>

      {/* Sticky submit */}
      <div style={{ padding: "12px 18px 18px", borderTop: "1px solid var(--app-border)", background: "var(--app-card)", display: "flex", flexDirection: "column", gap: 8 }}>
        {!edit && <div style={{ fontSize: 11.5, color: "#FF6F61", textAlign: "center", fontWeight: 500 }}>Resolve 1 error to continue</div>}
        <button className="btn btn-primary" disabled={!edit} style={{ width: "100%" }}>
          {edit ? "Save Changes" : "Add Employee"}
        </button>
      </div>
    </div>
  );
}

Object.assign(window, { FormScreen });
