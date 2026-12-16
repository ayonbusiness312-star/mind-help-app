(function () {
  "use strict";
  // Android JavaScript bridge wrapper. Native methods are provided by MainActivity.
  window.ParadoxBackup = {
    saveToDownloads: async function (payload) {
      if (!window.ParadoxBridge || typeof window.ParadoxBridge.saveToDownloads !== "function") {
        throw new Error("Android Downloads bridge is unavailable.");
      }
      const result = window.ParadoxBridge.saveToDownloads(String(payload.filename || "paradox-backup.json"), String(payload.content || ""));
      if (result !== "OK") throw new Error(result || "Backup could not be saved to Downloads.");
      return true;
    }
  };
})();