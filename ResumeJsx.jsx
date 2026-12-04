
import React, {useState} from "react";
import "./ResumeCss.css";

// Step 1: When User uploads resume PDF/DOC/Docx in choose files
//    Step 2: React sends POST request  - FormData containing the resume
//    Step 3: Java Servlet receives resume  - Extracts text and identifies skills 
//   Step 4: Servlet sends JSON response  - Detected skills: Java, React, SQL, JDBC
//    Step 5: React stores skills in an object  - Displays the extracted skills on the webpage 
//  resume	    - Stores the selected resume file
// skills	        - Stores the skills received from Servlet
// loading	        - Tracks whether the resume is being processed
// error	        - Stores error messages 

     
function ResumeApp() {

    const [result, setResult] = useState(null);
    const [skills, setSkills] = useState({});
const [loading, setLoading] = useState(false);
    const [jobDescription, setJobDescription] = useState("");
    const [resume, setResume] = useState(null);
    const [error, setError] = useState("");

{/* "event.target" refers to the file input.   "files" contains the selected files. [0] gets the first selected file. */}
    const handleFileChange = (event) => {
        const selectedFile = event.target.files[0];

        if (selectedFile) {

            // Check file size (6 MB)
            if (selectedFile.size > 6 * 1024 * 1024) {
                alert("File size must be less than 6 MB");
                event.target.value = "";
                return;
            }

{/* It is used to check whether the user has selected a PDF, DOC, or DOCX file before accepting it. */}
            // Check file format
            const allowedTypes = [
                "application/pdf",
                "application/msword",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            ];

{/* Suppose the user selects:MyResume.pdf which is pdf type then "selectedFile.type" returns application/pdf for doc it returns "msword" 
    "allowedTypes.includes(selectedFile.type)"  - Checks whether the selected file's MIME type exists in our allowed array "allowedTypes" */}
            if (!allowedTypes.includes(selectedFile.type)) {
                alert("Only PDF, DOC and DOCX files are allowed");
                event.target.value = "";
                return;
            }

            setResume(selectedFile);
        }
    };

{/* It is responsible for uploading the resume to the Servlet. here if (!resume) "resume" is a React state variable containing the selected file. Because we make "setResume(selectedFile)" in the above function. If the user hasn't selected anything: then it displays error message
  Here we use "setLoading(true)" which changes the loading state to true. As a result button becomes disabled and Button text changes to "Analyzing Resume" Because until resumme completely loaded we cannot perform other actions
  And setError("")   - Clears previous error message. 
  "FormData" is a JavaScript object used to send form data, including files, to the backend. Because we are uploading a PDF or DOC/DOCX file from React to a Java Servlet. We cannot simply send the file as an ordinary JSON object. Instead, we use FormData to send it as multipart form data.
  formData.append("resume", resume);  - "This line attaches the selected file to the FormData object."  For example, imagine the user selects:Sravan_Resume.pdf.  The FormData object now contains: "resume = Sravan_Resume.pdf" 
  body: formData   - This sends the selected resume inside the HTTP request body. React waits until the Servlet responds. so we use "await". If the response is unsuccessful, throw generates an error and moves execution to the catch block.
  const data = await response.json();  - It coverts the JSON response from servlets ingto javascript object. Now we can access the matched skills using: "data.skills" INitially we recieve an array. So we use map method which iterates through every skill and creates a new array containing two values like ["java": true, "python":false]. SO we are creating as pairs. Because JavaScript objects contain key-value pairs.
  Object.fromEntries(...) - It converts those pairs into a JavaScript object.  And finally we make setLOading(false) */}

    const handleUpload = async () => {
    if (!resume) {
        setError("Please select a resume first.");
        return;
    }

    setLoading(true);
    setError("");
    setResult(null);

    try {
        const formData = new FormData();

        formData.append("resume", resume);
        formData.append("jobDescription", jobDescription);

        const response = await fetch(
            "http://localhost:8080/ResumeAnalyzerServletProject/upload",
            {
                method: "POST",
                body: formData
            }
        );

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.error || "Resume processing failed.");
        }

        setResult(data);

    } catch (err) {
        setError(err.message);
    } finally {
        setLoading(false);
    }
};

  return (
    <div className="app">

      {/* Navigation Bar */}
      <nav className="navbar">
        <div className="logo">
          <span className="logo-icon">C</span>
          Career<span>Match</span>
        </div>

        <div className="nav-links">
          <a href="#">Resume Analysis</a>
          <a href="#how-it-works">How it works</a>
        </div>

        <div className="secure">
          <span></span> Secure Workspace
        </div>
      </nav>

      {/* Main Content */}
      <main className="container">

        {/* Heading */}
        <section className="intro">
          <p className="eyebrow">CAREER TOOLS</p>

          <h1>
            Make your next move
            <br />
            <span>with confidence.</span>
          </h1>

          <p className="intro-text">
            Upload your resume and add the job description.
            Get ready to understand how your experience
            matches the role.
          </p>

          <div className="features">
            <span>✓ PDF & Word supported</span>
            <span>✓ Files up to 6 MB</span>
            <span>✓ Private upload</span>
          </div>
        </section>

        {/* Upload Form */}
        <div className="upload-card">
           <form action="http://localhost:8080/ResumeAnalyzerServletProject/upload" method="POST" encType="multipart/form-data">
           

          {/* Resume Upload */}
          <div className="section-heading">
           
            
            <div>
              <p className="step">STEP 01 — YOUR DOCUMENT</p>
              <h2>Upload your resume</h2>
              <p>Choose the latest version of your resume.</p>
            </div>

            <div className="step-number">01/02</div>
          </div>

          <div className="upload-box">

            <div className="upload-icon">
              <svg
                width="28"
                height="28"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                strokeWidth="1.8"
                strokeLinecap="round"
                strokeLinejoin="round"
              >
                <path d="M12 16V4" />
                <path d="M7 9l5-5 5 5" />
                <path d="M4 16v3h16v-3" />
              </svg>
            </div>

            <h3>Drag and drop your resume here</h3>

            <p>
              or <span>browse files</span> from your device
            </p>

            <div className="file-types">
              <span>PDF</span>
              <span>DOC</span>
              <span>DOCX</span>
              <span>MAX 6 MB</span>
            </div>

{/* type ="file". This creates the Choose File button. When clicked, it opens your computer's file explorer.
accept=".pdf,.doc,.docx". This tells the browser which file types to display. */}
            <input
              type="file" name="resume"
              accept=".pdf"  onChange={handleFileChange}
            />

            {resume && (
                    <p>
                        Selected File: {resume.name}
                    </p>
                )}

{/* disabled={loading}  - If loading is true, the button becomes disabled. This prevents the user from clicking the button multiple times while the resume is being processed. It occurs whn ew click on the button
   {loading ? "Analyzing Resume..." : "Analyze Resume"}  - It is a ternary operator.   If loading is true, display Analyzing Resume.  If loading is false, display Analyze Resume.*/}
              
{error && <p>{error}</p>}
{error && (
    <div className="error-message">
        <h3>Upload Failed!</h3>
        <p>{error}</p>
    </div>
)}

{Object.keys(skills).length > 0 && (
    <div>
        <h2>Identified Skills</h2>

        {Object.keys(skills).map((skill) => (
            <p key={skill}>
                {skill} ✓
            </p>
        ))}
    </div>
)}
          </div>

          {/* Job Description */}
          <div className="section-heading job-heading">
            <div>
              <p className="step">STEP 02 — TARGET ROLE</p>
              <h2>Job description</h2>
              <p>
                Enter the skills and requirements the
                company expects.
              </p>
            </div>

            <div className="step-number">02/02</div>
          </div>

          <label>
            JOB DESCRIPTION & REQUIRED SKILLS
          </label>

          <textarea
    name="jobDescription"
    value={jobDescription}
    onChange={(e) => setJobDescription(e.target.value)}
    placeholder="Enter job description..."
    required
/>


          <div className="textarea-footer">
            <span>
              Include as much detail as possible.
            </span>

            <span>0 characters</span>
          </div>

          {/* Information Box */}
          <div className="info-box">
            <div className="info-icon">✦</div>

            <div>
              <h4>
                A better application starts with a clear match.
              </h4>

              <p>
                Use the exact job description from the
                role you are applying for.
              </p>
            </div>
          </div>

          {/* Submit Button */}
          <div className="submit-section">
            <p>
              🔒 Your information stays private and secure.
            </p>

            <button type="submit">
              Continue to analysis →
            </button>
          </div>
       </form>

        </div>
      
        {/* Footer */}
        <footer id="how-it-works">
          © 2026 CareerMatch
          <span> · </span>
          Built to support your next career step
        </footer>

      </main>
    </div>
  );
}

export default ResumeApp;
