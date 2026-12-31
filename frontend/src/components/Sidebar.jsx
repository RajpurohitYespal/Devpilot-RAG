import { Bot, GitBranch, GitPullRequest, LayoutDashboard, PanelLeftClose, PanelLeftOpen } from 'lucide-react'

const navItems = [
  { id: 'overview', label: 'Overview', icon: LayoutDashboard },
  { id: 'chat', label: 'Codebase chat', icon: Bot },
  { id: 'pulls', label: 'Pull requests', icon: GitPullRequest },
]

export default function Sidebar({ activeView, onNavigate, user, collapsed, onToggle }) {
  return (
    <aside className={`sidebar ${collapsed ? 'sidebar-collapsed' : ''}`}>
      <div className="brand">
        <div className="brand-mark"><GitBranch size={21} /></div>
        {!collapsed && <div><div className="brand-name">DevPilot</div><div className="brand-caption">CODE INTELLIGENCE</div></div>}
      </div>

      <div className="sidebar-label">{!collapsed && 'WORKSPACE'}</div>
      <nav className="nav-list">
        {navItems.map(({ id, label, icon: Icon }) => (
          <button
            key={id}
            className={`nav-item ${activeView === id ? 'nav-item-active' : ''}`}
            onClick={() => onNavigate(id)}
            title={collapsed ? label : undefined}
          >
            <Icon size={18} />
            {!collapsed && <span>{label}</span>}
          </button>
        ))}
      </nav>

      <div className="sidebar-bottom">
        <button className="collapse-button" onClick={onToggle} title={collapsed ? 'Expand sidebar' : 'Collapse sidebar'}>
          {collapsed ? <PanelLeftOpen size={18} /> : <PanelLeftClose size={18} />}
          {!collapsed && <span>Collapse sidebar</span>}
        </button>
        <div className="user-card">
          <div className="avatar">
            {user?.avatar_url ? <img src={user.avatar_url} alt="" /> : (user?.login || 'G').slice(0, 1).toUpperCase()}
          </div>
          {!collapsed && <div className="user-meta"><strong>{user?.name || user?.login || 'GitHub user'}</strong><span>@{user?.login || 'connected'}</span></div>}
          <span className="online-dot" />
        </div>
      </div>
    </aside>
  )
}
