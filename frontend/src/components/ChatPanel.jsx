import { useState } from 'react'
import { Bot, CornerDownLeft, FileCode2, LoaderCircle, Send, Sparkles, UserRound } from 'lucide-react'
import { chatWithCodebase } from '../api/devpilotApi'

const suggestions = [
  'Explain the overall architecture of this repository',
  'Where is authentication handled?',
  'How does repository indexing work?',
]

export default function ChatPanel({ repository }) {
  const [question, setQuestion] = useState('')
  const [messages, setMessages] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const sendQuestion = async (value = question) => {
    const cleanQuestion = value.trim()
    if (!cleanQuestion || !repository || loading) return
    setError('')
    setQuestion('')
    setMessages((current) => [...current, { role: 'user', content: cleanQuestion }])
    setLoading(true)
    try {
      const response = await chatWithCodebase(cleanQuestion, repository.owner.login, repository.name)
      setMessages((current) => [...current, { role: 'assistant', content: response.data?.answer || 'The backend returned an empty answer.', sources: response.data?.sources || [] }])
    } catch (err) {
      setError(err.response?.data?.message || err.message || 'Unable to get an answer. Check that the repository is indexed.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <section className="chat-layout">
      <div className="chat-main panel">
        <div className="panel-heading">
          <div><div className="panel-title"><Bot size={18} /> Ask your codebase</div><p>Answers are generated using relevant indexed code chunks.</p></div>
          <span className="ai-status"><span /> GEMINI AI</span>
        </div>
        <div className="chat-messages">
          {messages.length === 0 && (
            <div className="chat-empty">
              <div className="chat-empty-icon"><Sparkles size={24} /></div>
              <h2>What would you like to understand?</h2>
              <p>Ask a question about <strong>{repository?.full_name}</strong>. DevPilot will retrieve relevant code and cite its sources.</p>
              <div className="suggestion-list">
                {suggestions.map((item) => <button key={item} onClick={() => sendQuestion(item)}>{item}<CornerDownLeft size={14} /></button>)}
              </div>
            </div>
          )}
          {messages.map((message, index) => (
            <div className={`chat-message ${message.role}`} key={index}>
              <div className="message-avatar">{message.role === 'assistant' ? <Bot size={16} /> : <UserRound size={16} />}</div>
              <div className="message-body">
                <div className="message-author">{message.role === 'assistant' ? 'DevPilot AI' : 'You'}</div>
                <div className="message-content">{message.content}</div>
                {message.sources?.length > 0 && (
                  <div className="source-list">
                    <div className="source-heading">SOURCES</div>
                    {message.sources.map((source) => (
                      <div className="source-item" key={source.id}>
                        <FileCode2 size={14} />
                        <span>{source.filePath}</span>
                        <small>Lines {source.startLine}–{source.endLine}</small>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>
          ))}
          {loading && <div className="typing-indicator"><LoaderCircle size={16} className="spin" /> DevPilot is analyzing your code...</div>}
          <div className="chat-bottom-anchor" />
        </div>
        {error && <div className="inline-error">{error}</div>}
        <form className="chat-composer" onSubmit={(event) => { event.preventDefault(); sendQuestion() }}>
          <textarea value={question} onChange={(event) => setQuestion(event.target.value)} placeholder="Ask anything about your codebase..." rows={2} onKeyDown={(event) => { if (event.key === 'Enter' && !event.shiftKey) { event.preventDefault(); sendQuestion() } }} />
          <button type="submit" className="send-button" disabled={!question.trim() || loading}><Send size={17} /></button>
          <div className="composer-hint">Enter to send · Shift + Enter for new line</div>
        </form>
      </div>
      <aside className="chat-side panel">
        <div className="panel-title"><Sparkles size={17} /> Context</div>
        <div className="context-repo"><div className="repo-icon"><FileCode2 size={17} /></div><div><strong>{repository?.name}</strong><span>{repository?.full_name}</span></div></div>
        <div className="context-note"><ShieldCheckIcon /> Responses use retrieved repository context. Always verify important findings in the source code.</div>
        <div className="context-section"><span>SUPPORTED QUESTIONS</span><p>Architecture, methods, dependencies, data flow, API behavior and implementation details.</p></div>
      </aside>
    </section>
  )
}

function ShieldCheckIcon() {
  return <span className="shield-symbol">✓</span>
}
