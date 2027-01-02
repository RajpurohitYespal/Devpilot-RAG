
import { useEffect, useMemo, useState } from 'react'
import {
  Activity,
  AlertCircle,
  ArrowRight,
  Bot,
  Boxes,
  CheckCircle2,
  Code2,
  GitBranch,
  GitPullRequest,
  LoaderCircle,
  RefreshCw,
  Search,
  Sparkles,
} from 'lucide-react'

import Sidebar from './components/Sidebar'
import Topbar from './components/Topbar'
import LoginScreen from './components/LoginScreen'
import RepositoryCard from './components/RepositoryCard'
import ChatPanel from './components/ChatPanel'
import PullRequests from './components/PullRequests'
import RepositoryWorkspace from './components/RepositoryWorkspace'

import {
  getCurrentUser,
  getRepositories,
  getChunkCount,
  indexRepository,
} from './api/devpilotApi'

function getErrorMessage(error) {
  return (
      error?.response?.data?.message ||
      error?.response?.data?.error ||
      error?.message ||
      'Something went wrong.'
  )
}

export default function App() {
  const [user, setUser] = useState(null)
  const [authLoading, setAuthLoading] = useState(true)
  const [authError, setAuthError] = useState('')

  const [repositories, setRepositories] = useState([])
  const [reposLoading, setReposLoading] = useState(false)
  const [repoError, setRepoError] = useState('')

  const [selectedRepo, setSelectedRepo] = useState(null)
  const [workspaceRepo, setWorkspaceRepo] = useState(null)

  const [activeView, setActiveView] = useState('overview')
  const [search, setSearch] = useState('')

  const [indexingRepo, setIndexingRepo] = useState('')
  const [indexMessage, setIndexMessage] = useState('')
  const [chunkCount, setChunkCount] = useState(null)

  const [sidebarCollapsed, setSidebarCollapsed] = useState(false)

  // Check GitHub authentication
  useEffect(() => {
    let active = true

    getCurrentUser()
        .then((response) => {
          if (!active) return

          const data = response.data

          if (data && typeof data === 'object' && data.login) {
            setUser(data)
          } else {
            setAuthError(
                'Could not read your GitHub profile. Please sign in again.'
            )
          }
        })
        .catch(() => {
          if (active) {
            setAuthError(
                'Connect your GitHub account to open your DevPilot workspace.'
            )
          }
        })
        .finally(() => {
          if (active) setAuthLoading(false)
        })

    return () => {
      active = false
    }
  }, [])

  // Load GitHub repositories
  useEffect(() => {
    if (!user) return

    let active = true

    setReposLoading(true)
    setRepoError('')

    getRepositories()
        .then((response) => {
          if (!active) return

          const list = Array.isArray(response.data) ? response.data : []

          setRepositories(list)

          if (list.length && !selectedRepo) {
            setSelectedRepo(list[0])
          }
        })
        .catch((error) => {
          if (active) setRepoError(getErrorMessage(error))
        })
        .finally(() => {
          if (active) setReposLoading(false)
        })

    return () => {
      active = false
    }
  }, [user])

  // Load indexed chunk count
  useEffect(() => {
    let active = true

    async function loadCount() {
      if (!selectedRepo) {
        setChunkCount(null)
        return
      }

      try {
        const response = await getChunkCount(
            selectedRepo.owner.login,
            selectedRepo.name
        )

        if (active) setChunkCount(response.data)
      } catch {
        if (active) setChunkCount(null)
      }
    }

    loadCount()

    return () => {
      active = false
    }
  }, [selectedRepo])

  // Filter repositories
  const filteredRepos = useMemo(() => {
    const term = search.trim().toLowerCase()

    if (!term) return repositories

    return repositories.filter(
        (repo) =>
            (repo.full_name || repo.name || '').toLowerCase().includes(term) ||
            (repo.description || '').toLowerCase().includes(term)
    )
  }, [repositories, search])

  // Select repository and open workspace
  const chooseRepo = (repo) => {
    setSelectedRepo(repo)
    setWorkspaceRepo(repo)
    setIndexMessage('')
    setChunkCount(null)
    setActiveView('workspace')
  }

  // Select repository from Topbar
  const selectRepoByFullName = (fullName) => {
    const repo = repositories.find(
        (item) => item.full_name === fullName
    )

    if (repo) chooseRepo(repo)
  }

  // Index repository
  const handleIndex = async (repo = selectedRepo) => {
    if (!repo) return

    const fullName =
        repo.full_name || `${repo.owner.login}/${repo.name}`

    setIndexingRepo(fullName)
    setIndexMessage('')

    try {
      const response = await indexRepository(
          repo.owner.login,
          repo.name
      )

      setIndexMessage(
          typeof response.data === 'string'
              ? response.data
              : 'Repository indexing completed.'
      )

      const countResponse = await getChunkCount(
          repo.owner.login,
          repo.name
      )

      if (selectedRepo?.full_name === repo.full_name) {
        setChunkCount(countResponse.data)
      }
    } catch (error) {
      setIndexMessage(
          `Indexing failed: ${getErrorMessage(error)}`
      )
    } finally {
      setIndexingRepo('')
    }
  }

  // Authentication loading screen
  if (authLoading) {
    return (
        <div className="full-screen-loader">
          <div className="loader-logo">
            <GitBranch size={22} />
          </div>

          <LoaderCircle className="spin" size={20} />
          Connecting to GitHub...
        </div>
    )
  }

  // Login screen
  if (!user) {
    return <LoginScreen error={authError} />
  }

  // Page titles
  const pageTitle =
      activeView === 'workspace'
          ? 'Repository workspace'
          : activeView === 'chat'
              ? 'Codebase chat'
              : activeView === 'pulls'
                  ? 'Pull requests'
                  : 'Overview'

  const pageSubtitle =
      activeView === 'workspace'
          ? 'Explore your repository and its indexed code.'
          : activeView === 'chat'
              ? 'Ask questions and explore your repository with grounded AI answers.'
              : activeView === 'pulls'
                  ? 'Understand proposed changes and surface potential risks.'
                  : 'Your codebase intelligence workspace.'

  return (
      <div className="app-shell">
        <Sidebar
            activeView={activeView}
            onNavigate={setActiveView}
            user={user}
            collapsed={sidebarCollapsed}
            onToggle={() => setSidebarCollapsed((value) => !value)}
        />

        <main className="main-area">
          <Topbar
              title={pageTitle}
              subtitle={pageSubtitle}
              repositories={repositories}
              selectedRepo={selectedRepo}
              onSelectRepo={selectRepoByFullName}
          />

          <div className="page-content">
            {!selectedRepo && !reposLoading && (
                <div className="notice notice-info">
                  <AlertCircle size={17} />
                  Select a GitHub repository to get started.
                </div>
            )}

            {/* Overview */}
            {activeView === 'overview' && (
                <>
                  <section className="welcome-row">
                    <div>
                      <div className="welcome-kicker">
                        <Sparkles size={14} />
                        YOUR AI ENGINEERING WORKSPACE
                      </div>

                      <h2>
                        Welcome back, {user.name?.split(' ')[0] || user.login}.
                      </h2>

                      <p>
                        Connect a repository, index its code, and start asking
                        better questions.
                      </p>
                    </div>

                    {selectedRepo && (
                        <button
                            className="button button-primary"
                            onClick={() => handleIndex()}
                            disabled={!!indexingRepo}
                        >
                          <RefreshCw
                              size={15}
                              className={indexingRepo ? 'spin' : ''}
                          />
                          {indexingRepo ? 'Indexing...' : 'Index selected repo'}
                        </button>
                    )}
                  </section>

                  <section className="stats-grid">
                    <div className="stat-card">
                      <div className="stat-icon purple">
                        <Boxes size={18} />
                      </div>
                      <div>
                        <span>Repositories</span>
                        <strong>{repositories.length}</strong>
                        <small>Available to your GitHub account</small>
                      </div>
                    </div>

                    <div className="stat-card">
                      <div className="stat-icon blue">
                        <Code2 size={18} />
                      </div>
                      <div>
                        <span>Selected repository</span>
                        <strong className="stat-repo">
                          {selectedRepo?.name || '—'}
                        </strong>
                        <small>
                          {selectedRepo?.full_name || 'Choose a repository'}
                        </small>
                      </div>
                    </div>

                    <div className="stat-card">
                      <div className="stat-icon green">
                        <Boxes size={18} />
                      </div>
                      <div>
                        <span>Indexed chunks</span>
                        <strong>{chunkCount ?? '—'}</strong>
                        <small>Chunks currently available in the index</small>
                      </div>
                    </div>

                    <div className="stat-card">
                      <div className="stat-icon orange">
                        <Activity size={18} />
                      </div>
                      <div>
                        <span>Workspace status</span>
                        <strong className="status-ready">Connected</strong>
                        <small>GitHub OAuth session active</small>
                      </div>
                    </div>
                  </section>

                  {indexMessage && (
                      <div
                          className={`notice ${
                              indexMessage.toLowerCase().includes('failed')
                                  ? 'notice-error'
                                  : 'notice-success'
                          }`}
                      >
                        <CheckCircle2 size={17} />
                        {indexMessage}
                      </div>
                  )}

                  {repoError && (
                      <div className="notice notice-error">
                        <AlertCircle size={17} />
                        {repoError}
                      </div>
                  )}

                  <section className="section-block">
                    <div className="section-heading">
                      <div>
                        <h3>Your repositories</h3>
                        <p>Choose a repository to open its workspace.</p>
                      </div>

                      <div className="repo-search">
                        <Search size={15} />
                        <input
                            value={search}
                            onChange={(event) => setSearch(event.target.value)}
                            placeholder="Search repositories"
                        />
                      </div>
                    </div>

                    {reposLoading ? (
                        <div className="loading-state">
                          <LoaderCircle className="spin" />
                          Loading your repositories...
                        </div>
                    ) : filteredRepos.length ? (
                        <div className="repo-grid">
                          {filteredRepos.slice(0, 12).map((repo) => (
                              <RepositoryCard
                                  key={repo.id || repo.full_name}
                                  repository={repo}
                                  selected={
                                      selectedRepo?.full_name === repo.full_name
                                  }
                                  onSelect={chooseRepo}
                                  onIndex={handleIndex}
                                  indexing={indexingRepo === repo.full_name}
                              />
                          ))}
                        </div>
                    ) : (
                        <div className="empty-state">
                          <GitBranch size={28} />
                          <strong>No repositories found</strong>
                          <span>
                      Try another search or check your GitHub permissions.
                    </span>
                        </div>
                    )}
                  </section>

                  <section className="quick-start-grid">
                    <button
                        className="quick-start-card"
                        onClick={() => setActiveView('chat')}
                        disabled={!selectedRepo}
                    >
                      <div className="quick-icon">
                        <Bot size={19} />
                      </div>
                      <div>
                        <strong>Chat with your codebase</strong>
                        <span>
                      Ask questions and get answers with file citations.
                    </span>
                      </div>
                      <ArrowRight size={17} />
                    </button>

                    <button
                        className="quick-start-card"
                        onClick={() => setActiveView('pulls')}
                        disabled={!selectedRepo}
                    >
                      <div className="quick-icon quick-icon-green">
                        <GitPullRequest size={19} />
                      </div>
                      <div>
                        <strong>Review pull requests</strong>
                        <span>
                      Summarize changes and explore potential risks.
                    </span>
                      </div>
                      <ArrowRight size={17} />
                    </button>
                  </section>
                </>
            )}

            {/* Repository Workspace */}
            {activeView === 'workspace' && workspaceRepo && (
                <>
                  <section className="welcome-row">
                    <div>
                      <div className="welcome-kicker">
                        <Sparkles size={14} />
                        REPOSITORY WORKSPACE
                      </div>

                      <h2>{workspaceRepo.full_name}</h2>

                      <p>
                        Explore your repository and navigate its source files.
                      </p>
                    </div>

                    <button
                        className="button button-primary"
                        onClick={() => handleIndex(workspaceRepo)}
                        disabled={!!indexingRepo}
                    >
                      <RefreshCw
                          size={15}
                          className={indexingRepo ? 'spin' : ''}
                      />
                      {indexingRepo ? 'Indexing...' : 'Index repository'}
                    </button>
                  </section>

                  <section className="stats-grid">
                    <div className="stat-card">
                      <div className="stat-icon blue">
                        <Code2 size={18} />
                      </div>
                      <div>
                        <span>Repository</span>
                        <strong className="stat-repo">
                          {workspaceRepo.name}
                        </strong>
                        <small>{workspaceRepo.full_name}</small>
                      </div>
                    </div>

                    <div className="stat-card">
                      <div className="stat-icon green">
                        <Boxes size={18} />
                      </div>
                      <div>
                        <span>Indexed chunks</span>
                        <strong>{chunkCount ?? '—'}</strong>
                        <small>Chunks currently available in the index</small>
                      </div>
                    </div>
                  </section>

                  {indexMessage && (
                      <div
                          className={`notice ${
                              indexMessage.toLowerCase().includes('failed')
                                  ? 'notice-error'
                                  : 'notice-success'
                          }`}
                      >
                        <CheckCircle2 size={17} />
                        {indexMessage}
                      </div>
                  )}

                  <RepositoryWorkspace
                      key={workspaceRepo.full_name}
                      repository={workspaceRepo}
                  />

                  <section className="quick-start-grid">
                    <button
                        className="quick-start-card"
                        onClick={() => setActiveView('chat')}
                    >
                      <div className="quick-icon">
                        <Bot size={19} />
                      </div>
                      <div>
                        <strong>Chat with this repository</strong>
                        <span>Ask questions about your code.</span>
                      </div>
                      <ArrowRight size={17} />
                    </button>

                    <button
                        className="quick-start-card"
                        onClick={() => setActiveView('pulls')}
                    >
                      <div className="quick-icon quick-icon-green">
                        <GitPullRequest size={19} />
                      </div>
                      <div>
                        <strong>Review pull requests</strong>
                        <span>Analyze changes and potential risks.</span>
                      </div>
                      <ArrowRight size={17} />
                    </button>
                  </section>
                </>
            )}

            {/* Codebase Chat */}
            {activeView === 'chat' &&
                (selectedRepo ? (
                    <ChatPanel
                        key={selectedRepo.full_name}
                        repository={selectedRepo}
                    />
                ) : (
                    <div className="empty-state panel">
                      <Bot size={28} />
                      <strong>Select a repository first</strong>
                      <span>
                  Choose a repository from the selector above to start a
                  codebase conversation.
                </span>
                    </div>
                ))}

            {/* Pull Requests */}
            {activeView === 'pulls' &&
                (selectedRepo ? (
                    <PullRequests
                        key={selectedRepo.full_name}
                        repository={selectedRepo}
                    />
                ) : (
                    <div className="empty-state panel">
                      <GitPullRequest size={28} />
                      <strong>Select a repository first</strong>
                      <span>
                  Choose a repository to view its pull requests.
                </span>
                    </div>
                ))}

            <footer className="app-footer">
            <span>
              <GitBranch size={13} /> DEVPILOT
            </span>
              <span>AI-powered codebase & pull request intelligence</span>
              <span>Connected as @{user.login}</span>
            </footer>
          </div>
        </main>
      </div>
  )
}
