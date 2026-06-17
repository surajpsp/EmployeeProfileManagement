/* Sample data + helpers for the Employee Management app.
   Exported to window for use across all screen files. */

const DEPARTMENTS = [
  { key: "Engineering", color: "#6366F1" },
  { key: "Design",      color: "#EC4899" },
  { key: "Product",     color: "#F59E0B" },
  { key: "Marketing",   color: "#10B981" },
  { key: "Sales",       color: "#3B82F6" },
  { key: "Finance",     color: "#8B5CF6" },
  { key: "HR",          color: "#EF4444" },
];

const EMPLOYMENT_TYPES = ["Full-Time", "Part-Time", "Contract"];

const SKILLS = ["Kotlin", "Compose", "Swift", "Figma", "React", "SQL", "Python", "Go", "Design Systems", "Roadmap", "SEO", "Analytics"];

// avatar background palette (warm + cool mix)
const AV = ["#F2930D", "#6366F1", "#EC4899", "#10B981", "#9B3E20", "#3B82F6", "#8B5CF6", "#EF4444", "#0EA5E9", "#D97757"];

const EMPLOYEES = [
  { id: 1,  name: "Raj Patel",      title: "Principal Engineer",   dept: "Engineering", type: "Full-Time", salary: 3400000, joined: "2018-03-12", active: true,  gender: "Male",   email: "raj.patel@nimbus.co",    phone: "+91 98200 11234", skills: ["Kotlin","Go","SQL"],               address: "412, Koregaon Park, Pune 411001" },
  { id: 2,  name: "Omar Hassan",    title: "Group Product Manager", dept: "Product",     type: "Full-Time", salary: 3200000, joined: "2019-07-01", active: true,  gender: "Male",   email: "omar.hassan@nimbus.co",  phone: "+91 99876 55012", skills: ["Roadmap","Analytics"],            address: "88 MG Road, Bengaluru 560001" },
  { id: 3,  name: "Aisha Khan",     title: "Senior PM",            dept: "Product",     type: "Full-Time", salary: 2950000, joined: "2020-01-20", active: true,  gender: "Female", email: "aisha.khan@nimbus.co",   phone: "+91 90040 23410", skills: ["Roadmap","SQL"],                  address: "21 Banjara Hills, Hyderabad 500034" },
  { id: 4,  name: "Maya Sharma",    title: "Staff Engineer",       dept: "Engineering", type: "Full-Time", salary: 2850000, joined: "2017-11-05", active: true,  gender: "Female", email: "maya.sharma@nimbus.co",  phone: "+91 98111 78420", skills: ["Compose","Kotlin","Swift"],       address: "5C, Indiranagar, Bengaluru 560038" },
  { id: 5,  name: "Liam O'Brien",   title: "Senior Engineer",      dept: "Engineering", type: "Full-Time", salary: 2600000, joined: "2021-02-15", active: true,  gender: "Male",   email: "liam.obrien@nimbus.co",  phone: "+91 97400 90011", skills: ["React","Go"],                     address: "14 Hill View, Goa 403001" },
  { id: 6,  name: "Daniel Cho",     title: "Engineer II",          dept: "Engineering", type: "Full-Time", salary: 2400000, joined: "2021-09-30", active: false, gender: "Male",   email: "daniel.cho@nimbus.co",   phone: "+91 90909 44556", skills: ["Python","SQL"],                   address: "302 Sector 44, Gurugram 122003" },
  { id: 7,  name: "Nina Petrova",   title: "Finance Lead",         dept: "Finance",     type: "Full-Time", salary: 2300000, joined: "2019-05-18", active: true,  gender: "Female", email: "nina.petrova@nimbus.co", phone: "+91 98330 21987", skills: ["SQL","Analytics"],                address: "7 Marine Drive, Mumbai 400020" },
  { id: 8,  name: "Tom Becker",     title: "Account Executive",    dept: "Sales",       type: "Full-Time", salary: 2100000, joined: "2022-04-11", active: true,  gender: "Male",   email: "tom.becker@nimbus.co",   phone: "+91 96500 33221", skills: ["Analytics"],                      address: "63 Park Street, Kolkata 700016" },
  { id: 9,  name: "Wei Chen",       title: "Mobile Engineer",      dept: "Engineering", type: "Contract",  salary: 2050000, joined: "2023-01-09", active: true,  gender: "Prefer not to say", email: "wei.chen@nimbus.co", phone: "+91 90120 77654", skills: ["Swift","Compose"],     address: "9 Anna Salai, Chennai 600002" },
  { id: 10, name: "Priya Nair",     title: "Lead Designer",        dept: "Design",      type: "Full-Time", salary: 1950000, joined: "2020-08-24", active: true,  gender: "Female", email: "priya.nair@nimbus.co",   phone: "+91 98470 56128", skills: ["Figma","Design Systems"],         address: "33 Marine Lines, Kochi 682011" },
  { id: 11, name: "Kabir Singh",    title: "Backend Engineer",     dept: "Engineering", type: "Contract",  salary: 1800000, joined: "2022-11-02", active: false, gender: "Male",   email: "kabir.singh@nimbus.co",  phone: "+91 99100 88210", skills: ["Go","SQL","Python"],              address: "120 Civil Lines, Jaipur 302006" },
  { id: 12, name: "Sofia Garcia",   title: "Product Designer",     dept: "Design",      type: "Full-Time", salary: 1750000, joined: "2021-06-19", active: true,  gender: "Female", email: "sofia.garcia@nimbus.co", phone: "+91 90880 41200", skills: ["Figma","React"],                  address: "48 Residency Rd, Bengaluru 560025" },
  { id: 13, name: "Chloe Martin",   title: "HR Business Partner",  dept: "HR",          type: "Full-Time", salary: 1650000, joined: "2019-12-03", active: true,  gender: "Female", email: "chloe.martin@nimbus.co", phone: "+91 98215 60097", skills: ["Analytics"],                      address: "17 Brigade Rd, Bengaluru 560001" },
  { id: 14, name: "Elena Rossi",    title: "Growth Marketer",      dept: "Marketing",   type: "Part-Time", salary: 1200000, joined: "2023-03-27", active: true,  gender: "Female", email: "elena.rossi@nimbus.co",  phone: "+91 97650 12340", skills: ["SEO","Analytics"],                address: "5 FC Road, Pune 411004" },
];

// avatar color by id
function avColor(id) { return AV[(id - 1) % AV.length]; }
function deptColor(key) { const d = DEPARTMENTS.find(x => x.key === key); return d ? d.color : "#9DA3AF"; }
function initials(name) {
  const p = name.trim().split(/\s+/);
  return ((p[0]?.[0] || "") + (p[1]?.[0] || "")).toUpperCase();
}

// ₹ formatting (Indian grouping)
function formatINR(n) {
  const s = String(Math.round(n));
  if (s.length <= 3) return "₹" + s;
  const last3 = s.slice(-3);
  let rest = s.slice(0, -3);
  rest = rest.replace(/\B(?=(\d{2})+(?!\d))/g, ",");
  return "₹" + rest + "," + last3;
}
function shortINR(n) {
  if (n >= 10000000) return "₹" + (n / 10000000).toFixed(2).replace(/\.?0+$/, "") + " Cr";
  if (n >= 100000) return "₹" + (n / 100000).toFixed(1).replace(/\.0$/, "") + "L";
  return formatINR(n);
}
function fmtDate(iso) {
  const m = ["Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"];
  const d = new Date(iso);
  return d.getDate().toString().padStart(2, "0") + " " + m[d.getMonth()] + " " + d.getFullYear();
}

// dept summary aggregation
function deptSummary() {
  return DEPARTMENTS.map(d => {
    const emps = EMPLOYEES.filter(e => e.dept === d.key);
    const active = emps.filter(e => e.active).length;
    const avg = emps.length ? emps.reduce((s, e) => s + e.salary, 0) / emps.length : 0;
    return { key: d.key, color: d.color, count: emps.length, active, avg };
  }).filter(d => d.count > 0).sort((a, b) => b.count - a.count);
}

// top earners
function topEarners(n) {
  return [...EMPLOYEES].sort((a, b) => b.salary - a.salary).slice(0, n);
}

Object.assign(window, {
  DEPARTMENTS, EMPLOYMENT_TYPES, SKILLS, EMPLOYEES,
  avColor, deptColor, initials, formatINR, shortINR, fmtDate, deptSummary, topEarners,
});
