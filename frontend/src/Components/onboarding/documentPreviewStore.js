const DB_NAME = "cityspace-document-previews";
const STORE_NAME = "documents";
const DB_VERSION = 1;

const openDatabase = () =>
  new Promise((resolve, reject) => {
    if (!("indexedDB" in window)) {
      reject(new Error("IndexedDB is not available"));
      return;
    }

    const request = window.indexedDB.open(DB_NAME, DB_VERSION);

    request.onupgradeneeded = () => {
      const database = request.result;
      if (!database.objectStoreNames.contains(STORE_NAME)) {
        database.createObjectStore(STORE_NAME);
      }
    };

    request.onsuccess = () => resolve(request.result);
    request.onerror = () => reject(request.error);
  });

export const storeDocumentPreview = async (memberId, documentType, file) => {
  const database = await openDatabase();
  const storedIds = new Set(
    [
      memberId,
      sessionStorage.getItem("memberProfileId"),
      sessionStorage.getItem("cityspaceVendorId"),
      localStorage.getItem("memberProfileId"),
      localStorage.getItem("cityspaceVendorId"),
    ].filter(Boolean)
  );

  await new Promise((resolve, reject) => {
    const transaction = database.transaction(STORE_NAME, "readwrite");
    const store = transaction.objectStore(STORE_NAME);
    storedIds.forEach((id) => {
      store.put(file, `${id}:${documentType}`);
    });
    transaction.oncomplete = () => resolve();
    transaction.onerror = () => reject(transaction.error);
  });

  database.close();
};

export const getDocumentPreview = async (memberId, documentType) => {
  const database = await openDatabase();
  const ids = new Set(
    [
      memberId,
      sessionStorage.getItem("memberProfileId"),
      sessionStorage.getItem("cityspaceVendorId"),
      localStorage.getItem("memberProfileId"),
      localStorage.getItem("cityspaceVendorId"),
    ].filter(Boolean)
  );

  const readKey = (key) =>
    new Promise((resolve, reject) => {
      const transaction = database.transaction(STORE_NAME, "readonly");
      const request = transaction.objectStore(STORE_NAME).get(key);
      request.onsuccess = () => resolve(request.result || null);
      request.onerror = () => reject(request.error);
    });

  for (const id of ids) {
    const file = await readKey(`${id}:${documentType}`);
    if (file) {
      database.close();
      return file;
    }
  }

  const matchingKey = await new Promise((resolve, reject) => {
    const transaction = database.transaction(STORE_NAME, "readonly");
    const request = transaction.objectStore(STORE_NAME).getAllKeys();
    request.onsuccess = () => {
      const suffix = `:${documentType}`;
      resolve(
        (request.result || []).find(
          (key) => typeof key === "string" && key.endsWith(suffix)
        ) || null
      );
    };
    request.onerror = () => reject(request.error);
  });

  const file = matchingKey ? await readKey(matchingKey) : null;

  database.close();
  return file;
};
