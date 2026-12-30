// The app's main paths in Chrome, on the site as it is built, as the Maestro flows in app/maestro go them on a phone:
// the menu and the header's links lead to the pages, the language and the theme change, and the search opens a
// component's page. In a browser the address goes with the page: it is written as a page opens, Back goes to the one
// before, and an address opened afresh draws its own page. After a menu, a sheet or a dialog the page is read by its
// address, its title and its language (chrome.mjs says why), and the last test holds what a screen reader is left with.
// `./gradlew :app:webApp:browserTest` builds the site and runs this with Node's own test runner (chrome.mjs says what
// it is given).
import { test, before, after } from 'node:test';
import assert from 'node:assert/strict';
import { DRAWN, SKIP, open, serve } from './chrome.mjs';

const PHONE = { width: 390, height: 844 };
const TABLET = { width: 834, height: 1194 };
const DESKTOP = { width: 1440, height: 900 };

let site;

before(async () => { if (!SKIP) site = await serve(); });

after(() => site?.close());

// Opens `path` at `size`, waits for the app's header, and runs `check` on the page.
async function onPage(path, size, check) {
    const page = await open({ base: site.base, path, ...size });
    try {
        assert.equal(await page.until(DRAWN), true, `the app drew its first frame: ${page.report()}`);
        await page.shown('IconButton_theme');
        await check(page);
    } finally { await page.close(); }
}

test('the menu leads to a page, the address follows it and Back returns', { skip: SKIP }, () =>
    onPage('/', PHONE, async (page) => {
        await page.click('IconButton_openmenu');
        await page.click('Site_nav_installation');
        await page.waitFor('the Installation page', async () =>
            (await page.path()) === '/docs/installation' && (await page.title()) === 'Installation · Pantrix UI');
        await page.back();
        await page.waitFor('the home page again', async () =>
            (await page.path()) === '/' && (await page.title()) !== 'Installation · Pantrix UI');
    }));

test('the header\'s links lead to their parts on a desktop', { skip: SKIP }, () =>
    onPage('/', DESKTOP, async (page) => {
        await page.click('Button_nav_components');
        await page.shown('TextField_componentfilter');
        assert.equal(await page.path(), '/components');
        await page.click('Button_nav_references');
        await page.waitFor('the references', async () => (await page.path()) === '/references');
        await page.click('Site_home');
        await page.shown('Button_homebrowse');
        assert.equal(await page.path(), '/');
    }));

test('the download page asks GitHub for the desktop app\'s latest release', { skip: SKIP }, () =>
    // Whether GitHub answers is not the site's: the request itself was once refused by the browser before it was sent.
    onPage('/download', DESKTOP, async (page) => {
        await page.waitFor('the request', async () => page.loaded.some((path) => path.endsWith('/releases/latest')));
    }));

test('a tablet\'s header opens the search from its box', { skip: SKIP }, () =>
    onPage('/', TABLET, async (page) => {
        await page.click('Site_search');
        await page.click('TextField_search');
        await page.type('button');
        await page.shown('ListItem_searchresult_0');
    }));

test('the language menu turns the words and the address into Turkish and back', { skip: SKIP }, () =>
    onPage('/docs/installation', PHONE, async (page) => {
        await page.click('Button_language');
        await page.click('Menu_language.MenuItem_language_tr');
        await page.waitFor('the Turkish page', async () =>
            (await page.path()) === '/tr/docs/installation' && (await page.title()) === 'Kurulum · Pantrix UI');
        // The Turkish address, opened afresh, is drawn in Turkish, and its page says so.
        await page.goto('/tr/docs/installation');
        await page.waitFor('the Turkish words', async () => (await page.label('IconButton_search')) === 'Belgelerde ara');
        assert.equal(await page.lang(), 'tr');
        await page.click('Button_language');
        await page.click('Menu_language.MenuItem_language_en');
        await page.waitFor('the English page', async () =>
            (await page.path()) === '/docs/installation' && (await page.title()) === 'Installation · Pantrix UI');
    }));

test('the page says the language the app has turned to', { skip: SKIP }, () =>
    onPage('/docs/installation', PHONE, async (page) => {
        await page.click('Button_language');
        await page.click('Menu_language.MenuItem_language_tr');
        await page.waitFor('the Turkish page', async () => (await page.path()) === '/tr/docs/installation');
        await page.waitFor('the document in Turkish', async () => (await page.lang()) === 'tr');
    }));

test('the switch of the libraries changes the page and its address, and the next visit opens what its address says', { skip: SKIP }, () =>
    onPage('/components/button', PHONE, async (page) => {
        const chosen = (name) => async () => (await page.label('Button_library')) === `Library: ${name}`;
        await page.click('Button_library');
        await page.click('Menu_library.MenuItem_library_android');
        await page.waitFor('Jetpack Compose\'s address', async () => (await page.path()) === '/android/components/button');
        await page.waitFor('its title', async () => (await page.title()) === 'Button · Jetpack Compose · Pantrix UI');
        // The choice is kept nowhere: the site's address opens its first page for everyone, whatever was chosen last.
        await page.goto('/');
        await page.waitFor('the first page', chosen('Compose Multiplatform'));
        await page.waitFor('its own address', async () => (await page.path()) === '/');
        await page.goto('/foundations');
        await page.waitFor('a page of every library', chosen('Compose Multiplatform'));
        await page.goto('/tr/android');
        await page.waitFor('the library\'s own page', async () => (await page.title()) === 'Jetpack Compose tasarım sistemi · Pantrix UI');
    }));

test('the library chosen has its own guides, and the search leads to them', { skip: SKIP }, () =>
    onPage('/android/docs/guides', PHONE, async (page) => {
        await page.waitFor('its guides', async () => (await page.title()) === 'Guides · Jetpack Compose · Pantrix UI');
        await page.click('IconButton_search');
        await page.click('TextField_search');
        await page.type('semantics tree');
        const first = (words) => async () => (await page.label('ListItem_searchresult_0'))?.includes(words);
        await page.waitFor('what was typed found', first('A small semantics tree › 1. The problem'));
        await page.click('Site_searchFilter_guide');
        await page.waitFor('the guide alone', first('A small semantics tree\nGuide'));
        await page.click('ListItem_searchresult_0');
        await page.waitFor('the guide in the library\'s own words', async () =>
            (await page.path()) === '/android/docs/guides/semantics-tree' &&
            (await page.title()) === 'A small semantics tree · Jetpack Compose · Pantrix UI');
    }));

test('the theme button turns the dark theme on and off', { skip: SKIP }, () =>
    onPage('/', PHONE, async (page) => {
        assert.equal(await page.label('IconButton_theme'), 'Switch to the dark theme');
        await page.click('IconButton_theme');
        await page.waitFor('the dark theme', async () => (await page.label('IconButton_theme')) === 'Switch to the light theme');
        await page.click('IconButton_theme');
        await page.waitFor('the light theme', async () => (await page.label('IconButton_theme')) === 'Switch to the dark theme');
    }));

test('the search finds a component, keeps the components and opens its page', { skip: SKIP }, () =>
    onPage('/', PHONE, async (page) => {
        await page.click('IconButton_search');
        await page.click('TextField_search');
        await page.type('date picker');
        await page.shown('ListItem_searchresult_0');
        await page.waitFor('an API among the results', () => page.has('ListItem_searchresult_3'));
        await page.click('Site_searchFilter_component');
        await page.waitFor('the components alone', async () =>
            (await page.has('ListItem_searchresult_2')) && !(await page.has('ListItem_searchresult_3')));
        await page.click('ListItem_searchresult_0');
        await page.waitFor('Date Picker\'s page', async () =>
            (await page.path()) === '/components/date-picker' && (await page.title()) === 'Date Picker · Pantrix UI');
    }));

test('an address opened afresh draws its own page, its examples in view as the page scrolls', { skip: SKIP }, () =>
    onPage('/components/button', PHONE, async (page) => {
        await page.shown('Breadcrumb_page.Item_current');
        assert.equal(await page.label('Breadcrumb_page.Item_current'), 'Button');
        await page.scrollTo('SegmentButton_exampleplatform.Segment_ios');
        await page.click('SegmentButton_exampleplatform.Segment_ios');
    }));

test('once a menu has closed, what a screen reader reads is the page again', { skip: SKIP }, () =>
    onPage('/', PHONE, async (page) => {
        await page.click('IconButton_openmenu');
        await page.click('Site_nav_installation');
        await page.waitFor('the Installation page', async () => (await page.path()) === '/docs/installation');
        // The page's code tabs are below the fold on a phone: the copy is asked what it holds, not what is in view.
        await page.waitFor('the page in the copy, and nothing of the menu', async () =>
            (await page.has('Button_codetab0')) && !(await page.has('Site_nav_installation')));
    }));
