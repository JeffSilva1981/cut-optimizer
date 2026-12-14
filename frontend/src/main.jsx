import React, { useState } from 'react';
import { createRoot } from 'react-dom/client';
import './style.css';

const format = new Intl.NumberFormat('pt-BR');
const mm = value => format.format(value) + ' mm';
const newRow = () => ({ key: crypto.randomUUID(), length: '', quantity: '1', label: '' });

async function post(path, payload, token) {
  const response = await fetch('/api/' + path, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: 'Bearer ' + token } : {})
    },
    body: JSON.stringify(payload)
  });
  if (!response.ok) {
    const problem = await response.json().catch(() => ({}));
    const message = response.status === 401 && path === 'auth/login'
      ? 'E-mail ou senha inválidos.'
      : problem.detail || 'Não foi possível concluir a solicitação. Tente novamente.';
    throw Object.assign(new Error(message), { status: response.status });
  }
  return response;
}

function Rows({ rows, setRows, piece }) {
  const kind = piece ? 'peça' : 'barra';
  function update(key, field, value) {
    setRows(current => current.map(row => row.key === key ? { ...row, [field]: value } : row));
  }
  return <>
    {rows.map((row, index) => <div className={piece ? 'row piece' : 'row'} key={row.key}>
      {piece && <label>Identificação
        <input required pattern={String.raw`.*\S.*`} value={row.label}
          onChange={event => update(row.key, 'label', event.target.value)} />
      </label>}
      <label>Comprimento (mm)
        <input required type="number" min="1" max="2147483647" value={row.length}
          onChange={event => update(row.key, 'length', event.target.value)} />
      </label>
      <label>Quantidade
        <input required type="number" min="1" max="2147483647" value={row.quantity}
          onChange={event => update(row.key, 'quantity', event.target.value)} />
      </label>
      <button type="button" disabled={rows.length === 1} aria-label={'Remover ' + kind + ' ' + (index + 1)}
        onClick={() => setRows(current => current.filter(item => item.key !== row.key))}>Remover</button>
    </div>)}
    <button type="button" onClick={() => setRows(current => [...current, newRow()])}>+ Adicionar {kind}</button>
  </>;
}

function Result({ plan, download, edit, busy }) {
  const allocated = plan.barPlans.reduce((sum, bar) => sum + bar.pieces.length, 0);
  const pending = plan.uncutPieces.reduce((sum, piece) => sum + piece.quantity, 0);
  return <>
    <h1>Plano de corte</h1>
    <p className="muted">{plan.totalBarsUsed} barras usadas · {allocated} de {allocated + pending} peças alocadas · {mm(plan.totalRemainingLength)} de sobra física</p>
    <p>Você quer imprimir o plano ou editar as medidas e quantidades?</p>
    <div className="actions">
      <button className="primary" onClick={download} disabled={busy}>Abrir PDF para impressão</button>
      <button onClick={edit} disabled={busy}>Editar plano de corte</button>
    </div>
    {plan.barPlans.map((bar, index) => <section key={index}>
      <h2>Barra {index + 1} · {mm(bar.originalBarLength)}</h2>
      <p className="muted">{bar.cutCount} cortes · {mm(bar.remainingLength)} de sobra</p>
      <div className="diagram" aria-hidden="true">
        {bar.pieces.map((piece, offset) => <span key={offset} style={{ flexGrow: piece.length }}>{offset + 1}</span>)}
        {bar.remainingLength > 0 && <span className="remnant" style={{ flexGrow: bar.remainingLength }}>Sobra</span>}
      </div>
      <ol className="legend">{bar.pieces.map((piece, offset) => <li key={offset}>{piece.label} · {mm(piece.length)}</li>)}</ol>
    </section>)}
    <section>
      <h2>Barras inteiras disponíveis</h2>
      {plan.unusedBars.length ? <ul>{plan.unusedBars.map((bar, index) => <li key={index}>{bar.quantity} × {mm(bar.length)}</li>)}</ul> : <p>Nenhuma barra inteira disponível.</p>}
      <h2>Peças pendentes</h2>
      {pending ? <ul>{plan.uncutPieces.map((piece, index) => <li key={index}>{piece.label} · {piece.quantity} × {mm(piece.length)}</li>)}</ul> : <p>Nenhuma peça pendente.</p>}
    </section>
  </>;
}

function PasswordRecovery({ reset, back }) {
  return <>
    <h1>{reset ? 'Redefinir senha' : 'Esqueci minha senha'}</h1>
    <p id="recovery-status" className="muted">
      A recuperação de senha ainda não está disponível.
    </p>
    <div className="account-panel" aria-describedby="recovery-status">
      <fieldset disabled>
        {reset ? <>
          <label>Nova senha<input type="password" autoComplete="new-password" /></label>
          <label>Confirmar nova senha<input type="password" autoComplete="new-password" /></label>
        </> : <label>E-mail<input type="email" autoComplete="email" /></label>}
        <button className="primary" type="button">{reset ? 'Salvar nova senha' : 'Enviar link'}</button>
      </fieldset>
      <div className="account-action">
        <button type="button" onClick={back}>Voltar ao login</button>
      </div>
    </div>
  </>;
}

function App() {
  const [bars, setBars] = useState(() => [newRow()]);
  const [pieces, setPieces] = useState(() => [newRow()]);
  const [kerf, setKerf] = useState('2');
  const [view, setView] = useState(() =>
    window.location.pathname === '/redefinir-senha' ? 'reset' : 'form'
  );
  const [token, setToken] = useState('');
  const [plan, setPlan] = useState(null);
  const [submitted, setSubmitted] = useState(null);
  const [intent, setIntent] = useState(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [pdfLink, setPdfLink] = useState('');
  const [registeredEmail, setRegisteredEmail] = useState('');

  function show(next) {
    setError('');
    setView(next);
  }

  async function perform(action, accessToken) {
    if (!accessToken) {
      setIntent(action);
      show('login');
      return;
    }
    try {
      if (action.kind === 'preview') {
        const response = await post('cutting-plans/preview', action.payload, accessToken);
        setPlan(await response.json());
        setSubmitted(action.payload);
        if (pdfLink) URL.revokeObjectURL(pdfLink);
        setPdfLink('');
      } else {
        const response = await post('cutting-plans', action.payload, accessToken);
        if (!response.headers.get('content-type')?.includes('application/pdf')) {
          throw new Error('O servidor não retornou um PDF.');
        }
        const link = URL.createObjectURL(await response.blob());
        if (pdfLink) URL.revokeObjectURL(pdfLink);
        setPdfLink(link);
        setIntent(null);
        show('result');
        return link;
      }
      setIntent(null);
      show('result');
    } catch (failure) {
      if (failure.status === 401) {
        setToken('');
        setIntent(action);
        show('login');
        setError('Sua sessão expirou. Entre para continuar.');
        return;
      }
      setView(action.kind === 'preview' ? 'form' : 'result');
      setError(failure.message);
    }
  }

  async function run(action) {
    // Reserve the tab during the click, before the browser loses user activation.
    const pdfTab = action.kind === 'pdf' && token
      ? window.open('about:blank', '_blank')
      : null;

    if (pdfTab) pdfTab.opener = null;

    setBusy(true);
    setError('');
    let openedPdf = false;
    try {
      const link = await perform(action, token);
      if (link && pdfTab && !pdfTab.closed) {
        pdfTab.location.replace(link);
        openedPdf = true;
      }
    } finally {
      if (pdfTab && !openedPdf) pdfTab.close();
      setBusy(false);
    }
  }

  function submit(event) {
    event.preventDefault();
    const dimensions = row => ({ length: Number(row.length), quantity: Number(row.quantity) });
    run({ kind: 'preview', payload: {
      bars: bars.map(dimensions),
      pieces: pieces.map(row => ({ ...dimensions(row), label: row.label.trim() })),
      kerf: Number(kerf)
    } });
  }

  async function login(event) {
    event.preventDefault();
    const data = new FormData(event.currentTarget);
    setBusy(true);
    setError('');
    try {
      const response = await post('auth/login', { email: data.get('email'), password: data.get('password') });
      const { accessToken } = await response.json();
      if (!accessToken) throw new Error('O servidor não retornou o token de acesso.');
      setToken(accessToken);
      setRegisteredEmail('');
      if (intent) await perform(intent, accessToken);
      else show('form');
    } catch (failure) {
      setError(failure.message);
    } finally {
      setBusy(false);
    }
  }

  async function register(event) {
    event.preventDefault();
    const data = new FormData(event.currentTarget);
    const email = data.get('email').trim();
    const password = data.get('password');

    setError('');
    if (password !== data.get('confirmPassword')) {
      setError('As senhas precisam ser iguais.');
      return;
    }

    setBusy(true);
    try {
      await post('auth/register', {
        name: data.get('name').trim(),
        company: data.get('company').trim(),
        email,
        password
      });
      setRegisteredEmail(email);
      show('login');
    } catch (failure) {
      setError(failure.message);
    } finally {
      setBusy(false);
    }
  }

  function openAccountView(next) {
    setIntent(null);
    setRegisteredEmail('');
    show(next);
  }

  return <>
    <header>
      <strong>Cut Optimizer</strong>
      {!token && view === 'form' && <nav className="actions" aria-label="Conta">
        <button disabled={busy} onClick={() => openAccountView('login')}>Entrar</button>
        <button disabled={busy} onClick={() => openAccountView('register')}>Criar conta</button>
      </nav>}
      {token && <button disabled={busy} onClick={() => {
        setToken('');
        if (pdfLink) URL.revokeObjectURL(pdfLink);
        setPdfLink('');
        show('form');
      }}>Sair</button>}
    </header>
    <main className={view !== 'form' && view !== 'result' ? 'login' : undefined} aria-busy={busy}>
      {error && <p className="error" role="alert">{error}</p>}
      {view === 'form' && <>
        <h1>Dados do plano de corte</h1>
        <form onSubmit={submit}>
          <fieldset disabled={busy}>
            <section><h2>Barras disponíveis</h2><Rows rows={bars} setRows={setBars} /></section>
            <section><h2>Peças solicitadas</h2><Rows rows={pieces} setRows={setPieces} piece /></section>
            <section className="footer">
              <label>Largura do corte (mm)<input type="number" required min="0" max="2147483647" value={kerf}
                onChange={event => setKerf(event.target.value)} /></label>
              <button className="primary">{busy ? 'Calculando…' : 'Gerar plano de corte'}</button>
            </section>
          </fieldset>
        </form>
      </>}
      {view === 'login' && <>
        <h1>Entrar</h1>
        {registeredEmail
          ? <p className="muted" role="status">Conta criada. Entre com seu e-mail e senha.</p>
          : <p className="muted">Entre para continuar com seu plano de corte.</p>}
        <form onSubmit={login}>
          <fieldset disabled={busy}>
            <label>E-mail<input name="email" type="email" autoComplete="username"
              defaultValue={registeredEmail} required /></label>
            <label>Senha<input name="password" type="password" autoComplete="current-password" required /></label>
            <div className="actions">
              <button className="primary">{busy ? 'Entrando…' : 'Entrar'}</button>
              <button type="button" onClick={() => show(intent?.kind === 'pdf' ? 'result' : 'form')}>Voltar</button>
            </div>
          </fieldset>
        </form>
      </>}
      {view === 'login' && <div className="actions account-action">
        <button type="button" disabled={busy} onClick={() => show('forgot')}>Esqueci minha senha</button>
        <button type="button" disabled={busy} onClick={() => {
          setRegisteredEmail('');
          show('register');
        }}>Criar conta</button>
      </div>}
      {(view === 'forgot' || view === 'reset') && <PasswordRecovery reset={view === 'reset'} back={() => {
        if (view === 'reset') window.history.replaceState(null, '', '/');
        show('login');
      }} />}
      {view === 'register' && <>
        <h1>Criar conta</h1>
        <form onSubmit={register}>
          <fieldset disabled={busy}>
            <label>Nome<input name="name" autoComplete="name" required /></label>
            <label>Empresa<input name="company" autoComplete="organization" required /></label>
            <label>E-mail<input name="email" type="email" autoComplete="username" required /></label>
            <label>Senha<input name="password" type="password" autoComplete="new-password" required /></label>
            <label>Confirmar senha<input name="confirmPassword" type="password" autoComplete="new-password" required /></label>
            <div className="actions">
              <button className="primary">{busy ? 'Criando conta…' : 'Criar conta'}</button>
              <button type="button" onClick={() => show('login')}>Voltar ao login</button>
            </div>
          </fieldset>
        </form>
      </>}
      {view === 'result' && <>
        {pdfLink && <p role="status">PDF pronto. <a href={pdfLink} target="_blank" rel="noreferrer">Abrir PDF</a> · <a href={pdfLink} download="plano-de-corte.pdf">Baixar PDF</a></p>}
        <Result plan={plan} busy={busy} edit={() => show('form')}
          download={() => run({ kind: 'pdf', payload: submitted })} />
      </>}
    </main>
  </>;
}

createRoot(document.getElementById('root')).render(<App />);

