export type LayoutConfig = {
    appHeaderDisplay: boolean;
    appFooterDisplay: boolean;
};

export const LAYOUTS = {
    admin: { appHeaderDisplay: true, appFooterDisplay: true },
    auth: { appHeaderDisplay: false, appFooterDisplay: false },
    blank: { appHeaderDisplay: false, appFooterDisplay: false },
} as const;

export const getLayoutByUrl = (url: string): LayoutConfig => {
    if (url.startsWith("/register")) return LAYOUTS.auth;
    if (["/404", "/error", "/accessdenied"].includes(url)) return LAYOUTS.blank;
    return LAYOUTS.admin;
};
