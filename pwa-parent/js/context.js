import { s } from './strings.js';

/**
 * What every screen needs from the app shell. The shell fills in `navigate`,
 * `back` and `refresh`; screens read the copy from `s`.
 */
export const ctx = {
  s,
  /** Opens [path] ("/child/<id>") as a new history entry. */
  navigate: (path) => {},
  /** Goes back one screen, or to the children list when there is no earlier screen. */
  back: () => {},
  /** Re-renders the current screen on the next frame. */
  refresh: () => {},
};

export const ok = (data, offlineSince = null) => ({ kind: 'ok', data, offlineSince });
export const LOADING = { kind: 'loading' };
export const fail = (error) => ({ kind: 'error', error });
