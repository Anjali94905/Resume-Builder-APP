import { useState, useRef } from "react";

const STEPS = ["Profile", "Education", "Experience", "Skills & Projects", "Generate"];

const initialData = {
  name: "", email: "", phone: "", location: "", linkedin: "", github: "", website: "",
  summary: "",
  education: [{ school: "", degree: "", field: "", gpa: "", year: "", achievements: "" }],
  experience: [{ company: "", role: "", duration: "", description: "" }],
  skills: "", projects: [{ name: "", tech: "", description: "", link: "" }],
  targetRole: "", targetCompany: "", tone: "professional"
};

export default function App() {
  const [step, setStep] = useState(0);
  const [data, setData] = useState(initialData);
  const [output, setOutput] = useState({ resume: "", coverLetter: "", portfolio: "" });
  const [activeTab, setActiveTab] = useState("resume");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const outputRef = useRef(null);

  const update = (field, value) => setData(d => ({ ...d, [field]: value }));
  const updateNested = (field, idx, subfield, value) => {
    setData(d => {
      const arr = [...d[field]];
      arr[idx] = { ...arr[idx], [subfield]: value };
      return { ...d, [field]: arr };
    });
  };
  const addItem = (field, template) => setData(d => ({ ...d, [field]: [...d[field], template] }));
  const removeItem = (field, idx) => setData(d => ({ ...d, [field]: d[field].filter((_, i) => i !== idx) }));

  const generateContent = async () => {
    setLoading(true);
    setError("");
    const prompt = `You are an expert career coach and resume writer. Based on the following student profile, generate THREE distinct outputs:

STUDENT PROFILE:
Name: ${data.name}
Email: ${data.email}
Phone: ${data.phone}
Location: ${data.location}
LinkedIn: ${data.linkedin}
GitHub: ${data.github}
Website: ${data.website}

Target Role: ${data.targetRole}
Target Company: ${data.targetCompany}
Tone: ${data.tone}

Education:
${data.education.map(e => `- ${e.degree} in ${e.field} at ${e.school} (${e.year}) GPA: ${e.gpa}. ${e.achievements}`).join("\n")}

Experience:
${data.experience.map(e => `- ${e.role} at ${e.company} (${e.duration}): ${e.description}`).join("\n")}

Skills: ${data.skills}

Projects:
${data.projects.map(p => `- ${p.name} (${p.tech}): ${p.description} ${p.link ? "Link: " + p.link : ""}`).join("\n")}

Generate the following as JSON with keys "resume", "coverLetter", and "portfolio":

1. RESUME: A complete, ATS-optimized resume in plain text format with clear sections (Summary, Education, Experience, Projects, Skills). Use proper formatting with headers marked with === and bullet points with •. Make it compelling and tailored to the target role.

2. COVER LETTER: A personalized, engaging cover letter for the target role/company. If no target company, write a general one. Tone: ${data.tone}. 3-4 paragraphs.

3. PORTFOLIO BIO: A compelling personal portfolio description (300-400 words) that highlights unique strengths, story, and value proposition. Include sections: "About Me", "What I Build", "What I'm Looking For". Make it conversational yet professional.

Return ONLY valid JSON. No markdown code blocks.`;

    try {
      const res = await fetch("https://api.anthropic.com/v1/messages", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          model: "claude-sonnet-4-20250514",
          max_tokens: 3000,
          messages: [{ role: "user", content: prompt }]
        })
      });
      const json = await res.json();
      const text = json.content?.map(b => b.text || "").join("") || "";
      const clean = text.replace(/```json|```/g, "").trim();
      const parsed = JSON.parse(clean);
      setOutput(parsed);
      setTimeout(() => outputRef.current?.scrollIntoView({ behavior: "smooth" }), 100);
    } catch (e) {
      setError("Generation failed. Please check your inputs and try again.");
    }
    setLoading(false);
  };

  const copyToClipboard = (text) => {
    navigator.clipboard.writeText(text);
  };

  const hasOutput = output.resume || output.coverLetter || output.portfolio;

  return (
    <div style={{
      minHeight: "100vh",
      background: "#0a0a0f",
      fontFamily: "'Georgia', 'Times New Roman', serif",
      color: "#e8e4d8",
      overflowX: "hidden"
    }}>
      {/* Header */}
      <div style={{
        borderBottom: "1px solid #2a2a3a",
        padding: "24px 40px",
        display: "flex",
        alignItems: "center",
        justifyContent: "space-between",
        background: "linear-gradient(135deg, #0d0d18 0%, #0a0a0f 100%)"
      }}>
        <div>
          <div style={{ display: "flex", alignItems: "baseline", gap: 12 }}>
            <h1 style={{ margin: 0, fontSize: 28, fontWeight: 400, letterSpacing: "-0.5px", color: "#f0ead8" }}>
              Portfolio<span style={{ color: "#c4a96a" }}>AI</span>
            </h1>
            <span style={{ fontSize: 11, letterSpacing: "3px", color: "#6a6a8a", textTransform: "uppercase", fontFamily: "monospace" }}>Career Builder</span>
          </div>
          <p style={{ margin: "4px 0 0", fontSize: 13, color: "#5a5a7a", fontStyle: "italic" }}>
            Craft your professional story with intelligence
          </p>
        </div>
        <div style={{
          padding: "6px 16px",
          border: "1px solid #c4a96a44",
          borderRadius: 4,
          fontSize: 11,
          color: "#c4a96a",
          letterSpacing: "2px",
          textTransform: "uppercase",
          fontFamily: "monospace"
        }}>
          AI Powered
        </div>
      </div>

      <div style={{ maxWidth: 900, margin: "0 auto", padding: "40px 24px" }}>
        {/* Step Indicator */}
        <div style={{ display: "flex", alignItems: "center", marginBottom: 48, gap: 0 }}>
          {STEPS.map((s, i) => (
            <div key={i} style={{ display: "flex", alignItems: "center", flex: i < STEPS.length - 1 ? 1 : 0 }}>
              <button
                onClick={() => setStep(i)}
                style={{
                  width: 36, height: 36, borderRadius: "50%",
                  border: i === step ? "2px solid #c4a96a" : i < step ? "2px solid #4a7c5c" : "2px solid #2a2a3a",
                  background: i === step ? "#c4a96a22" : i < step ? "#4a7c5c22" : "transparent",
                  color: i === step ? "#c4a96a" : i < step ? "#4a7c5c" : "#4a4a6a",
                  fontSize: 13, cursor: "pointer", fontFamily: "monospace", fontWeight: 600,
                  transition: "all 0.2s", flexShrink: 0,
                  display: "flex", alignItems: "center", justifyContent: "center"
                }}
              >
                {i < step ? "✓" : i + 1}
              </button>
              <span style={{
                marginLeft: 8, fontSize: 11, letterSpacing: "1.5px", textTransform: "uppercase",
                color: i === step ? "#c4a96a" : "#4a4a6a", fontFamily: "monospace",
                whiteSpace: "nowrap", marginRight: 8
              }}>{s}</span>
              {i < STEPS.length - 1 && (
                <div style={{ flex: 1, height: 1, background: i < step ? "#4a7c5c44" : "#1a1a2a", margin: "0 8px" }} />
              )}
            </div>
          ))}
        </div>

        {/* Form Steps */}
        <div style={{
          background: "#0f0f1a",
          border: "1px solid #1e1e2e",
          borderRadius: 12,
          padding: 40,
          marginBottom: 32
        }}>
          {step === 0 && (
            <Section title="Personal Information" icon="◈">
              <Grid>
                <Field label="Full Name" value={data.name} onChange={v => update("name", v)} placeholder="Alexandra Chen" />
                <Field label="Email" value={data.email} onChange={v => update("email", v)} placeholder="alex@university.edu" />
                <Field label="Phone" value={data.phone} onChange={v => update("phone", v)} placeholder="+1 (555) 000-0000" />
                <Field label="Location" value={data.location} onChange={v => update("location", v)} placeholder="San Francisco, CA" />
                <Field label="LinkedIn" value={data.linkedin} onChange={v => update("linkedin", v)} placeholder="linkedin.com/in/alexchen" />
                <Field label="GitHub" value={data.github} onChange={v => update("github", v)} placeholder="github.com/alexchen" />
              </Grid>
            </Section>
          )}

          {step === 1 && (
            <Section title="Education" icon="◈">
              {data.education.map((edu, i) => (
                <ItemCard key={i} title={`Education ${i + 1}`} onRemove={i > 0 ? () => removeItem("education", i) : null}>
                  <Grid>
                    <Field label="School / University" value={edu.school} onChange={v => updateNested("education", i, "school", v)} placeholder="MIT" />
                    <Field label="Degree" value={edu.degree} onChange={v => updateNested("education", i, "degree", v)} placeholder="Bachelor of Science" />
                    <Field label="Field of Study" value={edu.field} onChange={v => updateNested("education", i, "field", v)} placeholder="Computer Science" />
                    <Field label="GPA (optional)" value={edu.gpa} onChange={v => updateNested("education", i, "gpa", v)} placeholder="3.8/4.0" />
                    <Field label="Graduation Year" value={edu.year} onChange={v => updateNested("education", i, "year", v)} placeholder="2025" />
                  </Grid>
                  <Field label="Achievements & Activities" value={edu.achievements} onChange={v => updateNested("education", i, "achievements", v)} placeholder="Dean's List, ACM President, Hackathon Winner..." multiline />
                </ItemCard>
              ))}
              <AddButton onClick={() => addItem("education", { school: "", degree: "", field: "", gpa: "", year: "", achievements: "" })} label="Add Education" />
            </Section>
          )}

          {step === 2 && (
            <Section title="Experience" icon="◈">
              {data.experience.map((exp, i) => (
                <ItemCard key={i} title={`Experience ${i + 1}`} onRemove={i > 0 ? () => removeItem("experience", i) : null}>
                  <Grid>
                    <Field label="Company / Organization" value={exp.company} onChange={v => updateNested("experience", i, "company", v)} placeholder="Google" />
                    <Field label="Role / Title" value={exp.role} onChange={v => updateNested("experience", i, "role", v)} placeholder="Software Engineering Intern" />
                    <Field label="Duration" value={exp.duration} onChange={v => updateNested("experience", i, "duration", v)} placeholder="Jun 2024 – Aug 2024" />
                  </Grid>
                  <Field label="Description (use bullet points for best results)" value={exp.description} onChange={v => updateNested("experience", i, "description", v)} placeholder="Built REST APIs that improved response time by 40%. Led team of 3 interns..." multiline />
                </ItemCard>
              ))}
              <AddButton onClick={() => addItem("experience", { company: "", role: "", duration: "", description: "" })} label="Add Experience" />
            </Section>
          )}

          {step === 3 && (
            <Section title="Skills & Projects" icon="◈">
              <Field label="Technical Skills (comma separated)" value={data.skills} onChange={v => update("skills", v)} placeholder="Python, React, Node.js, TensorFlow, AWS, SQL, Docker..." multiline />
              <div style={{ marginTop: 32 }}>
                <Label>Projects</Label>
                {data.projects.map((proj, i) => (
                  <ItemCard key={i} title={`Project ${i + 1}`} onRemove={i > 0 ? () => removeItem("projects", i) : null}>
                    <Grid>
                      <Field label="Project Name" value={proj.name} onChange={v => updateNested("projects", i, "name", v)} placeholder="Neural Network Visualizer" />
                      <Field label="Technologies Used" value={proj.tech} onChange={v => updateNested("projects", i, "tech", v)} placeholder="Python, D3.js, Flask" />
                      <Field label="Link (optional)" value={proj.link} onChange={v => updateNested("projects", i, "link", v)} placeholder="github.com/you/project" />
                    </Grid>
                    <Field label="Description & Impact" value={proj.description} onChange={v => updateNested("projects", i, "description", v)} placeholder="Built an interactive visualization tool for neural networks. 500+ GitHub stars..." multiline />
                  </ItemCard>
                ))}
                <AddButton onClick={() => addItem("projects", { name: "", tech: "", description: "", link: "" })} label="Add Project" />
              </div>
            </Section>
          )}

          {step === 4 && (
            <Section title="Generate Your Documents" icon="◈">
              <div style={{ marginBottom: 32 }}>
                <p style={{ color: "#8a8aa8", fontSize: 14, lineHeight: 1.7, fontStyle: "italic", margin: "0 0 24px" }}>
                  Customize the AI generation to tailor your documents perfectly.
                </p>
                <Grid>
                  <Field label="Target Role" value={data.targetRole} onChange={v => update("targetRole", v)} placeholder="Software Engineer, Data Scientist..." />
                  <Field label="Target Company (optional)" value={data.targetCompany} onChange={v => update("targetCompany", v)} placeholder="Google, Stripe, Startup..." />
                </Grid>
                <div style={{ marginTop: 20 }}>
                  <Label>Tone & Style</Label>
                  <div style={{ display: "flex", gap: 12, flexWrap: "wrap", marginTop: 8 }}>
                    {["professional", "creative", "technical", "entrepreneurial"].map(t => (
                      <button
                        key={t}
                        onClick={() => update("tone", t)}
                        style={{
                          padding: "8px 20px",
                          border: data.tone === t ? "1px solid #c4a96a" : "1px solid #2a2a3a",
                          borderRadius: 4,
                          background: data.tone === t ? "#c4a96a18" : "transparent",
                          color: data.tone === t ? "#c4a96a" : "#6a6a8a",
                          cursor: "pointer", fontSize: 12,
                          letterSpacing: "1.5px", textTransform: "capitalize",
                          fontFamily: "monospace", transition: "all 0.2s"
                        }}
                      >{t}</button>
                    ))}
                  </div>
                </div>
              </div>

              {error && (
                <div style={{ padding: "12px 16px", background: "#2a1a1a", border: "1px solid #5a2a2a", borderRadius: 6, color: "#c47a7a", fontSize: 13, marginBottom: 20 }}>
                  {error}
                </div>
              )}

              <button
                onClick={generateContent}
                disabled={loading || !data.name}
                style={{
                  width: "100%", padding: "18px 32px",
                  background: loading ? "#1a1a2a" : "linear-gradient(135deg, #c4a96a 0%, #a08040 100%)",
                  border: "none", borderRadius: 8,
                  color: loading ? "#4a4a6a" : "#0a0a0f",
                  fontSize: 14, fontWeight: 700, cursor: loading ? "not-allowed" : "pointer",
                  letterSpacing: "2px", textTransform: "uppercase",
                  fontFamily: "monospace", transition: "all 0.3s",
                  position: "relative", overflow: "hidden"
                }}
              >
                {loading ? (
                  <span style={{ display: "flex", alignItems: "center", justifyContent: "center", gap: 10 }}>
                    <span style={{
                      width: 14, height: 14, border: "2px solid #4a4a6a", borderTopColor: "#c4a96a",
                      borderRadius: "50%", display: "inline-block",
                      animation: "spin 0.8s linear infinite"
                    }} />
                    Crafting your documents...
                  </span>
                ) : "✦ Generate All Documents"}
              </button>
              {!data.name && <p style={{ textAlign: "center", color: "#4a4a6a", fontSize: 12, marginTop: 8, fontStyle: "italic" }}>Please fill in your name to continue</p>}
            </Section>
          )}
        </div>

        {/* Navigation */}
        <div style={{ display: "flex", justifyContent: "space-between" }}>
          <button
            onClick={() => setStep(s => Math.max(0, s - 1))}
            disabled={step === 0}
            style={{
              padding: "12px 28px", border: "1px solid #2a2a3a",
              background: "transparent", color: step === 0 ? "#2a2a3a" : "#8a8aa8",
              borderRadius: 6, cursor: step === 0 ? "not-allowed" : "pointer",
              fontSize: 13, letterSpacing: "1px", fontFamily: "monospace"
            }}
          >← Back</button>
          {step < STEPS.length - 1 && (
            <button
              onClick={() => setStep(s => Math.min(STEPS.length - 1, s + 1))}
              style={{
                padding: "12px 28px", border: "1px solid #c4a96a44",
                background: "#c4a96a12", color: "#c4a96a",
                borderRadius: 6, cursor: "pointer",
                fontSize: 13, letterSpacing: "1px", fontFamily: "monospace"
              }}
            >Next →</button>
          )}
        </div>

        {/* Output Section */}
        {hasOutput && (
          <div ref={outputRef} style={{ marginTop: 64 }}>
            <div style={{ textAlign: "center", marginBottom: 32 }}>
              <div style={{ width: 40, height: 1, background: "#c4a96a", margin: "0 auto 16px" }} />
              <h2 style={{ margin: 0, fontSize: 22, fontWeight: 400, color: "#f0ead8", letterSpacing: "-0.3px" }}>
                Your Generated Documents
              </h2>
              <p style={{ margin: "8px 0 0", color: "#5a5a7a", fontSize: 13, fontStyle: "italic" }}>
                Review, copy, and customize to your liking
              </p>
            </div>

            {/* Tabs */}
            <div style={{ display: "flex", gap: 4, marginBottom: 24, borderBottom: "1px solid #1e1e2e", paddingBottom: 0 }}>
              {[
                { key: "resume", label: "Resume" },
                { key: "coverLetter", label: "Cover Letter" },
                { key: "portfolio", label: "Portfolio Bio" }
              ].map(tab => (
                <button
                  key={tab.key}
                  onClick={() => setActiveTab(tab.key)}
                  style={{
                    padding: "10px 24px",
                    border: "none",
                    borderBottom: activeTab === tab.key ? "2px solid #c4a96a" : "2px solid transparent",
                    background: "transparent",
                    color: activeTab === tab.key ? "#c4a96a" : "#5a5a7a",
                    cursor: "pointer", fontSize: 13,
                    letterSpacing: "1.5px", textTransform: "uppercase",
                    fontFamily: "monospace", transition: "all 0.2s"
                  }}
                >{tab.label}</button>
              ))}
            </div>

            {/* Content */}
            <div style={{ position: "relative" }}>
              <pre style={{
                background: "#0a0a12",
                border: "1px solid #1e1e2e",
                borderRadius: 8,
                padding: 32,
                fontSize: 13,
                lineHeight: 1.8,
                color: "#c8c4b8",
                whiteSpace: "pre-wrap",
                wordBreak: "break-word",
                fontFamily: "monospace",
                maxHeight: 520,
                overflowY: "auto",
                margin: 0
              }}>
                {output[activeTab] || "No content generated for this section."}
              </pre>
              <button
                onClick={() => copyToClipboard(output[activeTab] || "")}
                style={{
                  position: "absolute", top: 16, right: 16,
                  padding: "6px 14px",
                  border: "1px solid #2a2a3a", background: "#0f0f1a",
                  color: "#8a8aa8", borderRadius: 4,
                  cursor: "pointer", fontSize: 11,
                  letterSpacing: "1.5px", textTransform: "uppercase",
                  fontFamily: "monospace", transition: "all 0.2s"
                }}
              >Copy</button>
            </div>

            <div style={{
              marginTop: 16,
              padding: "14px 20px",
              background: "#0c1218",
              border: "1px solid #1a2a1e",
              borderRadius: 6,
              fontSize: 12,
              color: "#5a8a6a",
              fontStyle: "italic"
            }}>
              💡 Pro tip: Review the content carefully and personalize specific details before submitting. AI-generated documents work best as a strong starting point.
            </div>
          </div>
        )}
      </div>

      <style>{`
        @keyframes spin { to { transform: rotate(360deg); } }
        * { box-sizing: border-box; }
        ::-webkit-scrollbar { width: 6px; }
        ::-webkit-scrollbar-track { background: #0a0a0f; }
        ::-webkit-scrollbar-thumb { background: #2a2a3a; border-radius: 3px; }
        input::placeholder, textarea::placeholder { color: #3a3a5a; }
        input:focus, textarea:focus { outline: none; border-color: #c4a96a88 !important; }
      `}</style>
    </div>
  );
}

function Section({ title, icon, children }) {
  return (
    <div>
      <div style={{ display: "flex", alignItems: "center", gap: 10, marginBottom: 28 }}>
        <span style={{ color: "#c4a96a", fontSize: 16 }}>{icon}</span>
        <h2 style={{ margin: 0, fontSize: 18, fontWeight: 400, color: "#f0ead8", letterSpacing: "-0.3px" }}>{title}</h2>
      </div>
      {children}
    </div>
  );
}

function Grid({ children }) {
  return <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(220px, 1fr))", gap: 16 }}>{children}</div>;
}

function Label({ children }) {
  return <label style={{ display: "block", fontSize: 11, letterSpacing: "2px", textTransform: "uppercase", color: "#6a6a8a", fontFamily: "monospace", marginBottom: 6 }}>{children}</label>;
}

function Field({ label, value, onChange, placeholder, multiline }) {
  const style = {
    width: "100%", padding: "10px 14px",
    background: "#080812", border: "1px solid #1e1e2e",
    borderRadius: 6, color: "#c8c4b8", fontSize: 13,
    fontFamily: "monospace", lineHeight: 1.5,
    transition: "border-color 0.2s"
  };
  return (
    <div style={{ marginBottom: 4 }}>
      <Label>{label}</Label>
      {multiline
        ? <textarea rows={3} value={value} onChange={e => onChange(e.target.value)} placeholder={placeholder} style={{ ...style, resize: "vertical" }} />
        : <input type="text" value={value} onChange={e => onChange(e.target.value)} placeholder={placeholder} style={style} />
      }
    </div>
  );
}

function ItemCard({ title, children, onRemove }) {
  return (
    <div style={{ background: "#08080f", border: "1px solid #1a1a2a", borderRadius: 8, padding: 24, marginBottom: 16, position: "relative" }}>
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: 16 }}>
        <span style={{ fontSize: 11, letterSpacing: "2px", color: "#4a4a6a", textTransform: "uppercase", fontFamily: "monospace" }}>{title}</span>
        {onRemove && (
          <button onClick={onRemove} style={{ background: "none", border: "none", color: "#5a3a3a", cursor: "pointer", fontSize: 16, padding: "0 4px" }}>×</button>
        )}
      </div>
      {children}
    </div>
  );
}

function AddButton({ onClick, label }) {
  return (
    <button onClick={onClick} style={{
      width: "100%", padding: "12px",
      border: "1px dashed #2a2a4a", background: "transparent",
      color: "#5a5a8a", borderRadius: 6, cursor: "pointer",
      fontSize: 12, letterSpacing: "1.5px", textTransform: "uppercase",
      fontFamily: "monospace", transition: "all 0.2s"
    }}>+ {label}</button>
  );
}