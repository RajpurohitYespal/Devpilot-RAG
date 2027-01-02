
import { useEffect, useMemo, useState } from 'react'
import {
    AlertCircle,
    ChevronDown,
    ChevronRight,
    File,
    Folder,
    FolderOpen,
    LoaderCircle,
    RefreshCw,
    Search,
} from 'lucide-react'
import { getRepositoryFiles } from '../api/devpilotApi'

function getFilesFromResponse(data) {
    if (Array.isArray(data)) return data
    if (Array.isArray(data?.files)) return data.files
    if (Array.isArray(data?.tree)) return data.tree
    if (Array.isArray(data?.content)) return data.content
    return []
}

export default function RepositoryWorkspace({ repository }) {
    const [files, setFiles] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [search, setSearch] = useState('')
    const [expandedFolders, setExpandedFolders] = useState({})

    const owner = repository?.owner?.login || repository?.owner
    const repo = repository?.name

    const loadFiles = async () => {
        if (!owner || !repo) {
            setLoading(false)
            return
        }

        setLoading(true)
        setError('')

        try {
            const response = await getRepositoryFiles(owner, repo)
            setFiles(getFilesFromResponse(response.data))
        } catch (err) {
            setError(
                err?.response?.data?.message ||
                err?.response?.data?.error ||
                err?.message ||
                'Unable to load repository files.'
            )
        } finally {
            setLoading(false)
        }
    }

    useEffect(() => {
        loadFiles()
    }, [owner, repo])

    const fileTree = useMemo(() => {
        const folders = new Set()
        const fileItems = []

        files.forEach((item) => {
            const path = item.path || item.name
            if (!path || typeof path !== 'string') return

            const parts = path.split('/')
            const isFolder = ['dir', 'tree', 'directory'].includes(item.type)

            const folderParts = isFolder ? parts : parts.slice(0, -1)

            for (let i = 1; i <= folderParts.length; i++) {
                folders.add(folderParts.slice(0, i).join('/'))
            }

            if (!isFolder) {
                fileItems.push({
                    ...item,
                    path,
                    name: item.name || parts[parts.length - 1],
                })
            }
        })

        const folderItems = Array.from(folders).map((path) => ({
            path,
            name: path.split('/').pop(),
            type: 'dir',
        }))

        return [...folderItems, ...fileItems].sort((a, b) => {
            const depthA = a.path.split('/').length
            const depthB = b.path.split('/').length

            if (depthA !== depthB) return depthA - depthB
            if (a.type === 'dir' && b.type !== 'dir') return -1
            if (a.type !== 'dir' && b.type === 'dir') return 1

            return (a.name || a.path || '').localeCompare(
                b.name || b.path || ''
            )
        })
    }, [files])

    const visibleItems = useMemo(() => {
        const term = search.trim().toLowerCase()

        if (term) {
            return fileTree.filter((item) =>
                item.path.toLowerCase().includes(term)
            )
        }

        return fileTree.filter((item) => {
            const parts = item.path.split('/')
            const parentPaths = parts.slice(0, -1).map((_, index) =>
                parts.slice(0, index + 1).join('/')
            )

            return parentPaths.every(
                (path) => expandedFolders[path] !== false
            )
        })
    }, [fileTree, search, expandedFolders])

    const toggleFolder = (path) => {
        setExpandedFolders((current) => ({
            ...current,
            [path]: current[path] === false,
        }))
    }

    const getFileUrl = (item) => {
        if (item.html_url) return item.html_url

        const branch = repository.default_branch || 'HEAD'
        const type = item.type === 'dir' ? 'tree' : 'blob'
        const encodedPath = item.path
            .split('/')
            .map(encodeURIComponent)
            .join('/')

        return `https://github.com/${owner}/${repo}/${type}/${branch}/${encodedPath}`
    }

    if (loading) {
        return (
            <div className="loading-state">
                <LoaderCircle className="spin" />
                Loading repository files...
            </div>
        )
    }

    return (
        <section className="section-block">
            <div className="section-heading">
                <div>
                    <h3>Repository files</h3>
                    <p>{repository.full_name || `${owner}/${repo}`}</p>
                </div>

                <button
                    className="button button-secondary button-small"
                    onClick={loadFiles}
                    disabled={loading}
                >
                    <RefreshCw size={14} />
                    Refresh
                </button>
            </div>

            <div className="repo-search">
                <Search size={15} />
                <input
                    value={search}
                    onChange={(event) => setSearch(event.target.value)}
                    placeholder="Search files and folders"
                />
            </div>

            {error && (
                <div className="notice notice-error">
                    <AlertCircle size={17} />
                    {error}
                </div>
            )}

            {!error && files.length === 0 && (
                <div className="empty-state">
                    <Folder size={28} />
                    <strong>No repository files found</strong>
                    <span>The repository API returned no files.</span>
                </div>
            )}

            {files.length > 0 && (
                <div className="repo-file-list">
                    <div className="repo-file-list-header">
                        <span>NAME</span>
                        <span>PATH</span>
                    </div>

                    {visibleItems.map((item) => {
                        const isFolder = ['dir', 'tree', 'directory'].includes(item.type)
                        const depth = item.path.split('/').length - 1
                        const expanded = expandedFolders[item.path] !== false

                        return (
                            <div
                                className="repo-file-row"
                                key={item.path}
                                style={{ paddingLeft: `${12 + depth * 20}px` }}
                            >
                                {isFolder ? (
                                    <button
                                        className="repo-file-name"
                                        onClick={() => toggleFolder(item.path)}
                                    >
                                        {expanded ? (
                                            <ChevronDown size={15} />
                                        ) : (
                                            <ChevronRight size={15} />
                                        )}
                                        {expanded ? (
                                            <FolderOpen size={16} />
                                        ) : (
                                            <Folder size={16} />
                                        )}
                                        <span>{item.name || item.path.split('/').pop()}</span>
                                    </button>
                                ) : (
                                    <a
                                        className="repo-file-name"
                                        href={getFileUrl(item)}
                                        target="_blank"
                                        rel="noreferrer"
                                    >
                                        <File size={16} />
                                        <span>{item.name || item.path.split('/').pop()}</span>
                                    </a>
                                )}

                                <span className="repo-file-path">{item.path}</span>
                            </div>
                        )
                    })}
                </div>
            )}
        </section>
    )
}
