import { ArrowUpRight, Code2, GitFork, Lock, RefreshCw } from 'lucide-react'

export default function RepositoryCard({ repository, selected, onSelect, onIndex, indexing }) {
  const fullName = repository.full_name || `${repository.owner?.login}/${repository.name}`
  return (
    <article className={`repo-card ${selected ? 'repo-card-selected' : ''}`}>
      <div className="repo-card-top">
        <div className="repo-icon"><Code2 size={19} /></div>
        <span className={`visibility-pill ${repository.private ? 'private' : ''}`}>
          {repository.private ? <Lock size={11} /> : null}
          {repository.private ? 'Private' : 'Public'}
        </span>
      </div>
      <button className="repo-name-button" onClick={() => onSelect(repository)}>{fullName}<ArrowUpRight size={15} /></button>
      <p className="repo-description">{repository.description || 'No repository description provided.'}</p>
      <div className="repo-meta">
        {repository.language && <span><i className="language-dot" />{repository.language}</span>}
        <span><GitFork size={13} />{repository.forks_count ?? 0}</span>
        <span>★ {repository.stargazers_count ?? 0}</span>
      </div>
      <div className="repo-card-actions">
        <button className="button button-secondary button-small" onClick={() => onSelect(repository)}>Open workspace</button>
        <button className="button button-primary button-small" onClick={() => onIndex(repository)} disabled={indexing}>
          <RefreshCw size={13} className={indexing ? 'spin' : ''} /> {indexing ? 'Indexing' : 'Index'}
        </button>
      </div>
    </article>
  )
}
