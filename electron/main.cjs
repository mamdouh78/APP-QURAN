const { app, BrowserWindow, Menu, Tray, nativeImage, session, shell, dialog } = require('electron');
const http = require('http');
const fs = require('fs');
const path = require('path');

let mainWindow = null;
let tray = null;
let staticServer = null;
let isQuitting = false;

const MIME_TYPES = {
  '.html': 'text/html; charset=utf-8',
  '.js': 'application/javascript; charset=utf-8',
  '.mjs': 'application/javascript; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.jpeg': 'image/jpeg',
  '.webp': 'image/webp',
  '.svg': 'image/svg+xml',
  '.ico': 'image/x-icon',
  '.mp3': 'audio/mpeg',
  '.wav': 'audio/wav',
  '.ogg': 'audio/ogg',
  '.woff2': 'font/woff2',
  '.woff': 'font/woff',
  '.ttf': 'font/ttf',
  '.wasm': 'application/wasm',
  '.txt': 'text/plain; charset=utf-8',
};

function resolveUserDataDir() {
  try {
    if (process.defaultApp || process.env.NODE_ENV === 'development') {
      const devDir = path.join(app.getPath('appData'), 'RafiqAlQuran_DevData');
      fs.mkdirSync(devDir, { recursive: true });
      return devDir;
    }

    // في النسخة المحمولة (Portable) يكون PORTABLE_EXECUTABLE_DIR هو المجلد الحقيقي لملف التشغيل
    const exeDir = process.env.PORTABLE_EXECUTABLE_DIR || path.dirname(process.execPath);
    const adjacentFolder = path.join(exeDir, 'RafiqAlQuran_Data');
    fs.mkdirSync(adjacentFolder, { recursive: true });
    const probe = path.join(adjacentFolder, '.write-probe');
    fs.writeFileSync(probe, 'ok');
    fs.unlinkSync(probe);
    return adjacentFolder;
  } catch (_) {
    try {
      const fallbackDir = path.join(app.getPath('appData'), 'RafiqAlQuran');
      fs.mkdirSync(fallbackDir, { recursive: true });
      return fallbackDir;
    } catch (__) {
      return app.getPath('userData');
    }
  }
}

const SHEIKH_FOLDERS = [
  'مشاري راشد العفاسي',
  'محمود خليل الحصري',
  'محمد صديق المنشاوي',
  'عبد الباسط عبد الصمد',
  'ماهر المعيقلي',
  'محمد جبريل',
  'سعود الشريم',
  'عبد الرحمن السديس',
  'ياسر الدوسري',
  'ناصر القطامي',
];

const MUEZZIN_FOLDERS = [
  'الشيخ علي أحمد ملا (الحرم المكي)',
  'الشيخ منصور الزهراني (الحرم النبوي)',
  'الشيخ فاروق حضراوي (الحرم المكي)',
  'الشيخ نايف فيدة (الحرم المكي)',
  'الشيخ علي أحمد ملا (مكة الكلاسيكي)',
  'مشاري راشد العفاسي (الكويت)',
  'مشاري راشد العفاسي (أذان الفجر)',
  'عبد الباسط عبد الصمد (مصر)',
  'الشيخ محمد رفعت (القاهرة)',
  'الشيخ مصطفى إسماعيل (مصر)',
  'الشيخ محمود علي البناء (القاهرة)',
  'الشيخ محمد صديق المنشاوي (مصر)',
  'الشيخ محمود خليل الحصري (القاهرة)',
  'الشيخ أبو العينين شعيشع (القاهرة)',
  'الشيخ سيد النقشبندي (مصر)',
  'الشيخ نصر الدين طوبار (مصر)',
  'الشيخ محمود الطوخي (مسجد الرفاعي)',
  'ناصر القطامي (الرياض)',
  'ياسر الدوسري (الحرم المكي)',
  'حمد الدغريري (جدة)',
  'الشيخ عمر القزابري (المغرب)',
  'الشيخ ناجي قزاز (المسجد الأقصى)',
  'التكبيرات',
];

function getAppBaseDir() {
  if (process.defaultApp || process.env.NODE_ENV === 'development') {
    return path.join(app.getPath('appData'), 'RafiqAlQuran_DevData');
  }
  return process.env.PORTABLE_EXECUTABLE_DIR || path.dirname(process.execPath);
}

function getMediaFolders() {
  const baseDir = getAppBaseDir();
  return {
    baseDir,
    sheikhsDir: path.join(baseDir, 'الشيوخ'),
    muezzinsDir: path.join(baseDir, 'المؤذنين'),
  };
}

function ensureMediaFolders() {
  try {
    const { sheikhsDir, muezzinsDir } = getMediaFolders();
    fs.mkdirSync(sheikhsDir, { recursive: true });
    fs.mkdirSync(muezzinsDir, { recursive: true });

    for (const name of SHEIKH_FOLDERS) {
      fs.mkdirSync(path.join(sheikhsDir, name), { recursive: true });
    }
    for (const name of MUEZZIN_FOLDERS) {
      fs.mkdirSync(path.join(muezzinsDir, name), { recursive: true });
    }

    const adhanTarget = path.join(
      muezzinsDir,
      MUEZZIN_FOLDERS[0],
      'adhan_makkah.mp3'
    );
    const adhanSrcCandidates = [
      path.join(__dirname, '..', 'dist', 'audio', 'adhan_makkah.mp3'),
      path.join(__dirname, '..', 'public', 'audio', 'adhan_makkah.mp3'),
    ];
    if (!fs.existsSync(adhanTarget)) {
      for (const src of adhanSrcCandidates) {
        if (fs.existsSync(src)) {
          fs.copyFileSync(src, adhanTarget);
          break;
        }
      }
    }
  } catch (_) {}
}

function createDesktopShortcut(force = false) {
  if (process.platform !== 'win32' || process.defaultApp || !app.isPackaged) {
    return false;
  }
  try {
    const desktopDir = app.getPath('desktop');
    const shortcutPath = path.join(desktopDir, 'رفيق القرآن الكريم.lnk');
    if (!force && fs.existsSync(shortcutPath)) {
      return true;
    }
    const targetExe = process.env.PORTABLE_EXECUTABLE_FILE || process.execPath;
    const cwd = path.dirname(targetExe);
    return shell.writeShortcutLink(shortcutPath, force ? 'replace' : 'create', {
      target: targetExe,
      cwd,
      description: 'رفيق القرآن الكريم الشامل',
      icon: targetExe,
      iconIndex: 0,
    });
  } catch (_) {
    return false;
  }
}

// يجب ضبط مسار بيانات المستخدم قبل requestSingleInstanceLock وقبل whenReady
app.setPath('userData', resolveUserDataDir());
app.commandLine.appendSwitch('autoplay-policy', 'no-user-gesture-required');

function createDistServer() {
  const distDir = path.join(__dirname, '..', 'dist');
  const indexHtmlPath = path.join(distDir, 'index.html');

  if (!fs.existsSync(indexHtmlPath)) {
    throw new Error(`Missing built UI at: ${indexHtmlPath}`);
  }

  const server = http.createServer((req, res) => {
    const rawUrl = (req.url || '/').split('?')[0];
    let decodedUrl = '/';
    try {
      decodedUrl = decodeURIComponent(rawUrl);
    } catch (_) {
      decodedUrl = rawUrl;
    }

    let safeRel = path.normalize(decodedUrl).replace(/^(\.\.[/\\])+/, '');
    if (safeRel === '/' || safeRel === '\\' || safeRel === '.') {
      safeRel = 'index.html';
    } else {
      safeRel = safeRel.replace(/^[/\\]+/, '');
    }

    let filePath = path.join(distDir, safeRel);
    try {
      if (!fs.existsSync(filePath) || fs.statSync(filePath).isDirectory()) {
        filePath = indexHtmlPath;
      }
    } catch (_) {
      filePath = indexHtmlPath;
    }

    const ext = path.extname(filePath).toLowerCase();
    const contentType = MIME_TYPES[ext] || 'application/octet-stream';

    fs.readFile(filePath, (err, data) => {
      if (err) {
        res.writeHead(404);
        res.end('Not Found');
        return;
      }
      res.writeHead(200, {
        'Content-Type': contentType,
        'Access-Control-Allow-Origin': '*',
      });
      res.end(data);
    });
  });

  return new Promise((resolve, reject) => {
    server.once('error', () => {
      server.listen(0, '127.0.0.1', () => {
        const addr = server.address();
        if (!addr || typeof addr === 'string') {
          reject(new Error('Failed to bind local desktop server'));
          return;
        }
        staticServer = server;
        resolve(`http://127.0.0.1:${addr.port}`);
      });
    });
    server.listen(41827, '127.0.0.1', () => {
      staticServer = server;
      resolve('http://127.0.0.1:41827');
    });
  });
}

function getAppIconPath() {
  const candidates = [
    path.join(__dirname, 'icon.png'),
    path.join(__dirname, '..', 'build', 'icon.png'),
    path.join(__dirname, '..', 'build', 'icon.ico'),
    path.join(__dirname, '..', 'dist', 'app-icon.jpg'),
  ];
  for (const candidate of candidates) {
    try {
      if (fs.existsSync(candidate)) return candidate;
    } catch (_) {}
  }
  return null;
}

async function createWindow() {
  const serverUrl = await createDistServer();
  const iconPath = getAppIconPath();

  // السماح لـ Web Audio API بتكبير صوت المقرئين والأذان دون قيود CORS
  session.defaultSession.webRequest.onHeadersReceived((details, callback) => {
    if (!details.url.startsWith('http://127.0.0.1')) {
      const headers = { ...(details.responseHeaders || {}) };
      delete headers['access-control-allow-origin'];
      delete headers['Access-Control-Allow-Origin'];
      headers['Access-Control-Allow-Origin'] = ['*'];
      callback({ responseHeaders: headers });
      return;
    }
    callback({ responseHeaders: details.responseHeaders });
  });

  session.defaultSession.setPermissionRequestHandler((_webContents, permission, callback) => {
    const allowed = new Set(['notifications', 'media', 'audioCapture', 'geolocation']);
    callback(allowed.has(permission));
  });

  mainWindow = new BrowserWindow({
    width: 1180,
    height: 820,
    minWidth: 440,
    minHeight: 680,
    show: false,
    title: 'رفيق القرآن الكريم الشامل',
    ...(iconPath ? { icon: iconPath } : {}),
    autoHideMenuBar: true,
    backgroundColor: '#020617',
    webPreferences: {
      preload: path.join(__dirname, 'preload.cjs'),
      contextIsolation: true,
      nodeIntegration: false,
      backgroundThrottling: false,
    },
  });

  mainWindow.setMenuBarVisibility(false);

  mainWindow.once('ready-to-show', () => {
    if (mainWindow) {
      mainWindow.show();
      mainWindow.focus();
    }
  });

  mainWindow.webContents.on('did-fail-load', (_event, errorCode, errorDescription) => {
    if (mainWindow && !mainWindow.isVisible()) {
      mainWindow.show();
    }
    dialog.showErrorBox(
      'رفيق القرآن الكريم',
      `تعذر تحميل واجهة التطبيق (${errorCode}): ${errorDescription}`
    );
  });

  mainWindow.webContents.setWindowOpenHandler(({ url }) => {
    if (url.startsWith('http://') || url.startsWith('https://')) {
      void shell.openExternal(url);
    }
    return { action: 'deny' };
  });

  await mainWindow.loadURL(serverUrl);
  if (mainWindow && !mainWindow.isVisible()) {
    mainWindow.show();
  }

  mainWindow.on('close', () => {
    isQuitting = true;
  });

  mainWindow.on('closed', () => {
    mainWindow = null;
    if (process.platform !== 'darwin') {
      app.quit();
    }
  });

  if (iconPath) {
    try {
      const img = nativeImage.createFromPath(iconPath);
      if (!img.isEmpty()) {
        const trayIcon = img.resize({ width: 16, height: 16 });
        tray = new Tray(trayIcon);
        tray.setToolTip('رفيق القرآن الكريم الشامل');
        tray.setContextMenu(
          Menu.buildFromTemplate([
            {
              label: 'إظهار رفيق القرآن',
              click: () => {
                if (mainWindow) {
                  if (mainWindow.isMinimized()) mainWindow.restore();
                  mainWindow.show();
                  mainWindow.focus();
                }
              },
            },
            {
              label: 'فتح مجلد الشيوخ',
              click: () => {
                ensureMediaFolders();
                void shell.openPath(getMediaFolders().sheikhsDir);
              },
            },
            {
              label: 'فتح مجلد المؤذنين',
              click: () => {
                ensureMediaFolders();
                void shell.openPath(getMediaFolders().muezzinsDir);
              },
            },
            {
              label: 'إنشاء اختصار على سطح المكتب',
              click: () => {
                const ok = createDesktopShortcut(true);
                if (ok) {
                  dialog.showMessageBox({
                    type: 'info',
                    title: 'رفيق القرآن الكريم',
                    message: 'تم إنشاء اختصار البرنامج على سطح المكتب بنجاح.',
                  });
                }
              },
            },
            { type: 'separator' },
            {
              label: 'إغلاق التطبيق',
              click: () => {
                isQuitting = true;
                app.quit();
              },
            },
          ])
        );
        tray.on('double-click', () => {
          if (mainWindow) {
            if (mainWindow.isMinimized()) mainWindow.restore();
            mainWindow.show();
            mainWindow.focus();
          }
        });
      }
    } catch (_) {
      tray = null;
    }
  }
}

const gotSingleLock = app.requestSingleInstanceLock();
if (!gotSingleLock) {
  app.quit();
} else {
  app.on('second-instance', () => {
    if (mainWindow) {
      if (mainWindow.isMinimized()) mainWindow.restore();
      mainWindow.show();
      mainWindow.focus();
    }
  });

  app.whenReady().then(async () => {
    try {
      ensureMediaFolders();
      createDesktopShortcut(false);
      await createWindow();
    } catch (err) {
      dialog.showErrorBox(
        'خطأ في تشغيل رفيق القرآن',
        err instanceof Error ? err.message : String(err)
      );
      app.quit();
    }
  });
}

app.on('before-quit', () => {
  isQuitting = true;
  if (tray) {
    try {
      tray.destroy();
    } catch (_) {}
    tray = null;
  }
  if (staticServer) {
    try {
      staticServer.close();
    } catch (_) {}
    staticServer = null;
  }
});

app.on('window-all-closed', () => {
  if (process.platform !== 'darwin') {
    app.quit();
  }
});
