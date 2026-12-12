import React from 'react';
import ReactDOM from 'react-dom/client';
import App from './App';
import './index.css';

try {
  const w = window as unknown as { __REACT_DEVTOOLS_GLOBAL_HOOK__?: Record<string, unknown> };
  const hook = w.__REACT_DEVTOOLS_GLOBAL_HOOK__;
  if (hook && typeof hook === 'object') {
    let nextId = 0;
    const noop = () => {};
    if (typeof hook.inject !== 'function') hook.inject = () => nextId++;
    if (typeof hook.onScheduleFiberRoot !== 'function') hook.onScheduleFiberRoot = noop;
    if (typeof hook.onCommitFiberRoot !== 'function') hook.onCommitFiberRoot = noop;
    if (typeof hook.onPostCommitFiberRoot !== 'function') hook.onPostCommitFiberRoot = noop;
    if (typeof hook.onCommitFiberUnmount !== 'function') hook.onCommitFiberUnmount = noop;
    if (typeof hook.setStrictMode !== 'function') hook.setStrictMode = noop;
  }
} catch {
  // ignore read-only hook environments
}

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>
);
