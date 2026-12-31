import { useEffect, useState } from 'react'
import { GitPullRequest, ExternalLink, FileCode2, LoaderCircle, Sparkles, X } from 'lucide-react'
import { analyzePullRequest, getPullRequests } from '../api/devpilotApi'

export default function PullRequests({ repository }) {
  const [pulls, setPulls] = useState([])
  const [loading, setLoading] = useState(false)
  const [selectedState, setSelectedState] = useState('open')
  const [analyzing, setAnalyzing] = useState(null)
  const [analysis, setAnalysis] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    async function load() {
      if (!repository) return
      setLoading(true)
      setError('')
      setAnalysis(null)
      try {
        const response = await getPullRequests(repository.owner.login, repository.name, selectedState)
        if (active) setPulls(Array.isArray(response.data) ? response.data : [])
      } catch (err) {
        if (active) setError(err.response?.data?.message || err.message || 'Could not load pull requests.')
      } finally {
        if (active) setLoading(false)
      }
    }
    load()
    return () => { active = false }
  }, [repository, selectedState])

  const runAnalysis = async (pull) => {
    setAnalyzing(pull.number)
    setError('')
    setAnalysis(null)
    try {
      const response = await analyzePullRequest(repository.owner.login, repository.name, pull.number)
      setAnalysis(response.data)
    } catch (err) {
      setError(err.response?.data?.message || err.message || 'PR analysis failed.')
    } finally {
      setAnalyzing(null)
    }
  }

  return (
    <div className="pulls-layout">
      <section className="panel pulls-panel">
        <div className="panel-heading">
          <div><div className="panel-title"><GitPullRequest size={18} /> Pull requests</div><p>Review proposed changes with AI-powered analysis.</p></div>
          <select className="state-select" value={selectedState} onChange={(event) => setSelectedState(event.target.value)}>
            <option value="open">Open</option><option value="closed">Closed</option><option value="all">All</option>
          </select>
        </div>
        {loading ? <div className="loading-state"><LoaderCircle className="spin" /> Loading pull requests...</div> :
          pulls.length === 0 ? <div className="empty-state"><GitPullRequest size={28} /><strong>No {selectedState} pull requests</strong><span>There are no pull requests to display for this repository.</span></div> :
          <div className="pull-list">
            {pulls.map((pull) => (
              <article className="pull-row" key={pull.id || pull.number}>
                <div className="pull-icon"><GitPullRequest size={18} /></div>
                <div className="pull-info">
                  <strong>#{pull.number} {pull.title}</strong>
                  <span>{pull.user?.login ? `Opened by ${pull.user.login}` : 'GitHub pull request'} · {pull.state}</span>
                </div>
                <div className="pull-actions">
                  {pull.html_url && <a className="icon-link" href={pull.html_url} target="_blank" rel="noreferrer" title="Open on GitHub"><ExternalLink size={16} /></a>}
                  <button className="button button-primary button-small" onClick={() => runAnalysis(pull)} disabled={analyzing !== null}>
                    {analyzing === pull.number ? <LoaderCircle size={14} className="spin" /> : <Sparkles size={14} />}
                    {analyzing === pull.number ? 'Analyzing' : 'Analyze'}
                  </button>
                </div>
              </article>
            ))}
          </div>}
        {error && <div className="inline-error">{error}</div>}
      </section>

      {analysis && (
        <section className="panel analysis-panel">
          <div className="panel-heading">
            <div><div className="panel-title"><Sparkles size={18} /> AI analysis · PR #{analysis.pullNumber}</div><p>{analysis.title}</p></div>
            <button className="icon-button" onClick={() => setAnalysis(null)} aria-label="Close analysis"><X size={17} /></button>
          </div>
          <div className="analysis-content">{analysis.analysis}</div>
          {analysis.sources?.length > 0 && <div className="analysis-sources"><strong>Referenced code</strong>{analysis.sources.map((source) => <div className="source-item" key={source.id}><FileCode2 size={14} /><span>{source.filePath}</span><small>Lines {source.startLine}–{source.endLine}</small></div>)}</div>}
          <div className="analysis-disclaimer">AI-generated review suggestions are not guaranteed to identify every issue. Verify findings before acting on them.</div>
        </section>
      )}
    </div>
  )
}
