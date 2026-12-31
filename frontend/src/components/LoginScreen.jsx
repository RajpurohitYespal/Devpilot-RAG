import { ArrowRight, Bot, Github, GitBranch, ShieldCheck, Sparkles } from 'lucide-react'
import { loginWithGitHub } from '../api/devpilotApi'

export default function LoginScreen({ error }) {
  return (
    <main className="login-page">
      <div className="login-glow login-glow-one" />
      <div className="login-glow login-glow-two" />
      <div className="login-card">
        <div className="login-brand">
          <div className="brand-mark brand-mark-large"><GitBranch size={26} /></div>
          <span>DEVPILOT</span>
        </div>
        <div className="login-badge"><Sparkles size={14} /> AI-POWERED DEVELOPER WORKSPACE</div>
        <h1>Understand your codebase.<br /><span>Ship with confidence.</span></h1>
        <p className="login-description">
          Explore repositories, ask questions about your code, and get grounded AI insights on pull requests.
        </p>
        <button className="github-login-button" onClick={loginWithGitHub}>
          <Github size={19} /> Continue with GitHub <ArrowRight size={17} />
        </button>
        {error && <div className="login-error">{error}</div>}
        <div className="login-benefits">
          <div><ShieldCheck size={16} /><span>Your GitHub permissions are respected</span></div>
          <div><Bot size={16} /><span>Answers grounded in indexed source code</span></div>
        </div>
        <div className="login-footer">DEVTOOLS, REIMAGINED <span>•</span> BUILT FOR DEVELOPERS</div>
      </div>
    </main>
  )
}
