"use strict";
(self["webpackChunkgoliath"] = self["webpackChunkgoliath"] || []).push([["home"],{

/***/ "./src/home.tsx":
/*!**********************!*\
  !*** ./src/home.tsx ***!
  \**********************/
/***/ ((__unused_webpack_module, exports, __webpack_require__) => {


Object.defineProperty(exports, "__esModule", ({ value: true }));
const socket_io_client_1 = __webpack_require__(/*! socket.io-client */ "./node_modules/socket.io-client/build/cjs/index.js");
console.log("Creating home socket");
const homeSocket = (0, socket_io_client_1.io)("/home");
homeSocket.on("testMessage", str => {
    console.log(str);
});


/***/ })

},
/******/ __webpack_require__ => { // webpackRuntimeModules
/******/ var __webpack_exec__ = (moduleId) => (__webpack_require__(__webpack_require__.s = moduleId))
/******/ var __webpack_exports__ = (__webpack_exec__("./src/home.tsx"));
/******/ }
]);
//# sourceMappingURL=data:application/json;charset=utf-8;base64,eyJ2ZXJzaW9uIjozLCJmaWxlIjoiaG9tZS5qcyIsIm1hcHBpbmdzIjoiOzs7Ozs7Ozs7OztBQUFBLDZIQUFvQztBQUVwQyxPQUFPLENBQUMsR0FBRyxDQUFDLHNCQUFzQixDQUFDLENBQUM7QUFDcEMsTUFBTSxVQUFVLEdBQUcseUJBQUUsRUFBQyxPQUFPLENBQUMsQ0FBQztBQUUvQixVQUFVLENBQUMsRUFBRSxDQUFDLGFBQWEsRUFBRSxHQUFHLENBQUMsRUFBRTtJQUMvQixPQUFPLENBQUMsR0FBRyxDQUFDLEdBQUcsQ0FBQyxDQUFDO0FBQ3JCLENBQUMsQ0FBQyIsInNvdXJjZXMiOlsid2VicGFjazovL2dvbGlhdGgvLi9zcmMvaG9tZS50c3giXSwic291cmNlc0NvbnRlbnQiOlsiaW1wb3J0IHtpb30gZnJvbSBcInNvY2tldC5pby1jbGllbnRcIjtcclxuXHJcbmNvbnNvbGUubG9nKFwiQ3JlYXRpbmcgaG9tZSBzb2NrZXRcIik7XHJcbmNvbnN0IGhvbWVTb2NrZXQgPSBpbyhcIi9ob21lXCIpO1xyXG5cclxuaG9tZVNvY2tldC5vbihcInRlc3RNZXNzYWdlXCIsIHN0ciA9PiB7XHJcbiAgICBjb25zb2xlLmxvZyhzdHIpO1xyXG59KSJdLCJuYW1lcyI6W10sInNvdXJjZVJvb3QiOiIifQ==