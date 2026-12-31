import { ChevronDown, Github, Search } from 'lucide-react'

export default function Topbar({ title, subtitle, repositories, selectedRepo, onSelectRepo }) {
  return (
    <header className="topbar">
      <div className="page-heading">
        <div className="eyebrow">DEVPILOT WORKSPACE</div>
        <h1>{title}</h1>
        {subtitle && <p>{subtitle}</p>}
      </div>
      <div className="topbar-actions">
        <label className="repo-select-wrap">
          <Github size={16} />
          <select
            value={selectedRepo?.full_name || ''}
            onChange={(event) => onSelectRepo(event.target.value)}
            aria-label="Select repository"
          >
            <option value="">Select repository</option>
            {repositories.map((repo) => (
              <option key={repo.id || repo.full_name} value={repo.full_name}>
                {repo.full_name || `${repo.owner?.login}/${repo.name}`}
              </option>
            ))}
          </select>
          <ChevronDown size={14} className="select-chevron" />
        </label>
      </div>
    </header>
  )
}
