const { app, BrowserWindow, Menu, Tray, nativeImage, session, shell } = require('electron');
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
  '.svg': 'image/svg+xml',
  '.ico': 'image/x-icon',
  '.mp3': 'audio/mpeg',
  '.wav': 'audio/wav',
  '.ogg': 'audio/ogg',
  '.woff2': 'font/woff2',
  '.woff': 'font/woff',
  '.ttf': 'font/ttf',
};

function createDistServer() {
  const distDir = path.join(__dirname, '..', 'dist');
  const server = http.createServer((req, res) => {
    const reqUrl = (req.url || '/').split('?')[0];
    let safeRel = path.normalize(decodeURIComponent(reqUrl)).replace(/^(\.\.[/\\])+/, '');
    if (safeRel === '/' || safeRel === '\\' || safeRel === '.') {
      safeRel = 'index.html';
    } else {
      safeRel = safeRel.replace(/^[/\\]+/, '');
    }

    let filePath = path.join(distDir, safeRel);
    if (!fs.existsSync(filePath) || fs.statSync(filePath).isDirectory()) {
      filePath = path.join(distDir, 'index.html');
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

  return new Promise((resolve) => {
    server.once('error', () => {
      server.listen(0, '127.0.0.1', () => {
        const addr = server.address();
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
  const localIcon = path.join(__dirname, 'icon.png');
  if (fs.existsSync(localIcon)) return localIcon;
  const pngPath = path.join(__dirname, '..', 'build', 'icon.png');
  if (fs.existsSync(pngPath)) return pngPath;
  return path.join(__dirname, '..', 'dist', 'app-icon.jpg');
}

async function createWindow() {
  // جعل مجلد البيانات والتحميلات (الملفات الصوتية، المصاحف، المؤذنين، الإعدادات) بجوار ملف التشغيل .exe
  if (process.defaultApp || process.env.NODE_ENV === 'development') {
    app.setPath('userData', path.join(app.getPath('userData'), '..', 'RafiqAlQuran_Data'));
  } else {
    const exeDir = path.dirname(process.execPath);
    const adjacentFolder = path.join(exeDir, 'تحميلات_وبيانات_رفيق_القرآن');
    if (!fs.existsSync(adjacentFolder)) {
      try {
        fs.mkdirSync(adjacentFolder, { recursive: true });
      } catch (_) {}
    }
    app.setPath('userData', adjacentFolder);
  }

  const serverUrl = await createDistServer();
  const iconPath = getAppIconPath();

  // السماح لـ Web Audio API بتكبير صوت المقرئين والأذان دون قيود CORS
  session.defaultSession.webRequest.onHeadersReceived((details, callback) => {
    if (!details.url.startsWith('http://127.0.0.1')) {
      const headers = { ...details.responseHeaders };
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
    title: 'رفيق القرآن الكريم الشامل',
    icon: iconPath,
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

  mainWindow.webContents.setWindowOpenHandler(({ url }) => {
    if (url.startsWith('http://') || url.startsWith('https://')) {
      void shell.openExternal(url);
    }
    return { action: 'deny' };
  });

  await mainWindow.loadURL(serverUrl);

  mainWindow.on('close', (e) => {
    if (!isQuitting && tray) {
      e.preventDefault();
      mainWindow.hide();
    }
  });

  mainWindow.on('closed', () => {
    mainWindow = null;
  });

  const trayIcon = nativeImage.createFromPath(iconPath).resize({ width: 16, height: 16 });
  tray = new Tray(trayIcon);
  tray.setToolTip('رفيق القرآن الكريم الشامل');
  tray.setContextMenu(
    Menu.buildFromTemplate([
      {
        label: 'فتح رفيق القرآن',
        click: () => {
          if (mainWindow) {
            mainWindow.show();
            mainWindow.focus();
          }
        },
      },
      { type: 'separator' },
      {
        label: 'إغلاق التطبيق نهائياً',
        click: () => {
          isQuitting = true;
          app.quit();
        },
      },
    ])
  );
  tray.on('double-click', () => {
    if (mainWindow) {
      mainWindow.show();
      mainWindow.focus();
    }
  });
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

  app.whenReady().then(() => {
    void createWindow();
  });
}

app.on('before-quit', () => {
  isQuitting = true;
  if (staticServer) {
    try {
      staticServer.close();
    } catch (_) {}
  }
});

app.on('window-all-closed', () => {
  if (process.platform !== 'darwin' && isQuitting) {
    app.quit();
  }
});
