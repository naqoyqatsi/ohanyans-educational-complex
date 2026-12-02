import { ctx } from './context.js';
import { children, settings } from './storage.js';
import { notificationsModel } from './viewmodels.js';
import { closeMenu } from './ui.js';
import { childrenScreen } from './screens/children.js';
import { notificationsScreen } from './screens/notifications.js';
import { addChildScreen } from './screens/add.js';
import { childScreen } from './screens/child.js';
import { settingsScreen } from './screens/settings.js';
import { aboutScreen } from './screens/about.js';

/**
 * Hash routes: "#/" children list, "#/notifications", "#/settings", "#/about",
 * "#/add", "#/edit/<id>", "#/child/<id>". Each history entry records its
 * depth, so Back knows whether an earlier screen of the app is there to return to.
 */
function route(path) {
  const [, name = '', id = null] = path.split('/');
  switch (name) {
    case 'notifications': return () => notificationsScreen();
    case 'settings': return () => settingsScreen();
    case 'about': return () => aboutScreen();
    case 'add': return () => addChildScreen();
    case 'edit': return children.find(id) ? () => addChildScreen(id) : null;
    case 'child': return children.find(id) ? () => childScreen(id) : null;
    case '': return () => childrenScreen();
    default: return null;
  }
}

const currentPath = () => location.hash.replace(/^#/, '') || '/';
const depth = () => history.state?.depth ?? 0;

const root = document.getElementById('app');
let screen = null;
let screenPath = null;
let pending = 0;
/** Scroll offsets by scroll key and path, so returning to a screen finds its place. */
const scrolls = new Map();

ctx.navigate = (path) => {
  history.pushState({ depth: depth() + 1 }, '', `#${path}`);
  show();
};

ctx.back = () => {
  if (depth() > 0) history.back();
  else {
    history.replaceState({ depth: 0 }, '', '#/');
    show();
  }
};

ctx.refresh = () => {
  if (!pending) pending = requestAnimationFrame(render);
};

function show() {
  closeMenu();
  const path = currentPath();
  const make = route(path);
  if (!make) {
    // A child that was removed, or an unknown address: back to the list.
    history.replaceState({ depth: 0 }, '', '#/');
    return show();
  }
  if (path !== screenPath) {
    saveScrolls();
    screen?.dispose?.();
    screen = make();
    screenPath = path;
    root.replaceChildren();
  }
  render();
}

function saveScrolls() {
  root.querySelectorAll('[data-scroll-key]').forEach((el) => {
    scrolls.set(`${screenPath} ${el.dataset.scrollKey}`, [el.scrollTop, el.scrollLeft]);
  });
}

function render() {
  cancelAnimationFrame(pending);
  pending = 0;
  applyTheme();
  if (!screen) return;
  if (screen.static && root.firstChild) return;
  saveScrolls();
  root.replaceChildren(screen.render());
  root.querySelectorAll('[data-scroll-key]').forEach((el) => {
    const saved = scrolls.get(`${screenPath} ${el.dataset.scrollKey}`);
    if (saved) [el.scrollTop, el.scrollLeft] = saved;
  });
  screen.afterRender?.(root);
}

const ThemeColors = { light: '#F6F6F3', dark: '#101214', solarized: '#FDF6E3' };
const darkQuery = matchMedia('(prefers-color-scheme: dark)');

function applyTheme() {
  const theme = settings.theme;
  const resolved = theme === 'system' ? (darkQuery.matches ? 'dark' : 'light') : theme;
  const html = document.documentElement;
  html.dataset.theme = resolved;
  html.style.colorScheme = resolved === 'dark' ? 'dark' : 'light';
  document.querySelector('meta[name=theme-color]').content = ThemeColors[resolved];
  document.title = ctx.s.appName;
}

async function start() {
  await children.load();
  addEventListener('popstate', show);
  darkQuery.addEventListener('change', ctx.refresh);
  addEventListener('resize', ctx.refresh);
  notificationsModel.start();

  // Only a fresh launch opens the chosen child, over the list so Back still reaches it.
  if (!history.state) {
    history.replaceState({ depth: 0 }, '', '#/');
    const startChild = settings.startChild;
    if (startChild && children.find(startChild)) history.pushState({ depth: 1 }, '', `#/child/${startChild}`);
  }
  show();
}

if ('serviceWorker' in navigator) {
  navigator.serviceWorker.register('./sw.js').then((registration) => {
    document.addEventListener('visibilitychange', () => {
      if (document.visibilityState === 'visible') registration.update().catch(() => {});
    });
  }).catch(() => {});
}

start();
