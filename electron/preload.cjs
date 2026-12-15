const { contextBridge } = require('electron');

contextBridge.exposeInMainWorld('rafiqDesktop', {
  isElectron: true,
  platform: process.platform,
});
