import React from 'react';
import { Copy, Loader2, Sparkles } from 'lucide-react';
import { useMemo, useState } from 'react';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

const examples = [
  'Restarting after a long content break and reintroducing myself',
  'Lessons from Amazon SDE2 life that students can apply',
  'Helping Indian engineers build better productivity habits'
];

export default function App() {
  const [contentType, setContentType] = useState('reel');
  const [context, setContext] = useState(examples[0]);
  const [goal, setGoal] = useState('Build trust with Indian software engineers and young professionals');
  const [ideas, setIdeas] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const canSubmit = useMemo(() => context.trim() && goal.trim() && !loading, [context, goal, loading]);

  async function generateIdeas(event) {
    event.preventDefault();
    if (!canSubmit) return;

    setLoading(true);
    setError('');
    setIdeas([]);

    try {
      const response = await fetch(`${API_BASE_URL}/content-ideas`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ contentType, context, goal })
      });

      if (!response.ok) {
        const payload = await response.json().catch(() => ({}));
        throw new Error(payload.message || 'Could not generate ideas');
      }

      const payload = await response.json();
      setIdeas(payload.ideas || []);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  function copyIdea(idea) {
    const text = [
      idea.title,
      `Hook: ${idea.hook}`,
      `Outline: ${idea.scriptOutline}`,
      `Caption: ${idea.caption}`,
      `CTA: ${idea.cta}`
    ].join('\n\n');
    navigator.clipboard?.writeText(text);
  }

  return (
    <main className="app-shell">
      <section className="workspace">
        <div className="header">
          <div>
            <p className="eyebrow">Instagram strategy cockpit</p>
            <h1>Gagan's AI Content Strategist</h1>
          </div>
          <div className="profile-pill">
            <Sparkles size={18} />
            <span>SDE2 at Amazon</span>
          </div>
        </div>

        <div className="layout">
          <form className="composer" onSubmit={generateIdeas}>
            <fieldset>
              <legend>Content type</legend>
              <div className="segmented">
                {['reel', 'post', 'story'].map((type) => (
                  <button
                    type="button"
                    className={contentType === type ? 'active' : ''}
                    onClick={() => setContentType(type)}
                    key={type}
                  >
                    {type}
                  </button>
                ))}
              </div>
            </fieldset>

            <label>
              Context
              <textarea value={context} onChange={(event) => setContext(event.target.value)} rows={6} />
            </label>

            <div className="chips">
              {examples.map((example) => (
                <button type="button" key={example} onClick={() => setContext(example)}>
                  {example}
                </button>
              ))}
            </div>

            <label>
              Goal
              <input value={goal} onChange={(event) => setGoal(event.target.value)} />
            </label>

            <button className="primary" disabled={!canSubmit}>
              {loading ? <Loader2 className="spin" size={18} /> : <Sparkles size={18} />}
              Generate 5 ideas
            </button>

            {error && <p className="error">{error}</p>}
          </form>

          <section className="results" aria-live="polite">
            {ideas.length === 0 && !loading && (
              <div className="empty-state">
                <h2>Ready for a new content sprint</h2>
                <p>Enter a context and goal, then generate ideas shaped around software engineering, Amazon life, productivity, travel, and growth.</p>
              </div>
            )}

            {loading && (
              <div className="empty-state">
                <Loader2 className="spin" size={28} />
                <h2>Building creator-specific ideas</h2>
              </div>
            )}

            {ideas.map((idea, index) => (
              <article className="idea-card" key={`${idea.title}-${index}`}>
                <div className="idea-top">
                  <span>{String(index + 1).padStart(2, '0')}</span>
                  <button type="button" title="Copy idea" onClick={() => copyIdea(idea)}>
                    <Copy size={16} />
                  </button>
                </div>
                <h2>{idea.title}</h2>
                <dl>
                  <dt>Hook</dt>
                  <dd>{idea.hook}</dd>
                  <dt>Script outline</dt>
                  <dd>{idea.scriptOutline}</dd>
                  <dt>Caption</dt>
                  <dd>{idea.caption}</dd>
                  <dt>CTA</dt>
                  <dd>{idea.cta}</dd>
                </dl>
              </article>
            ))}
          </section>
        </div>
      </section>
    </main>
  );
}
