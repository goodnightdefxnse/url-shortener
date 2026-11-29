(ns url-shortener.server
  (:require [ring.adapter.jetty :refer [run-jetty]]
            [clojure.string :as str]
            [url-shortener.db :as db])
  (:import [java.net URLDecoder]
           [org.eclipse.jetty.http UriCompliance]
           [org.eclipse.jetty.server HttpConnectionFactory]))

;; Формирование HTTP-ответа
(defn- make-response [status body]
  {:status status
   :headers {"Content-Type" "text/plain; charset=utf-8"}
   :body body})

;; Декодирование URL из пути запроса
(defn- decode-path-segment [value]
  (try
    (URLDecoder/decode value "UTF-8")
    (catch IllegalArgumentException _
      nil)))

;; Проверка обычного URL
(defn- valid-url? [url]
  (and (string? url)
       (not (str/blank? url))
       (or (str/starts-with? (str/lower-case url) "http://")
           (str/starts-with? (str/lower-case url) "https://"))))

;; Генерация короткого URL
(defn- generate-short-url []
  (loop []
    (let [short-url (subs (str (java.util.UUID/randomUUID)) 0 8)]
      (if (db/find-url short-url)
        (recur)
        short-url))))

;; Создание короткой ссылки
(defn- create-url [normal-url]
  (if (valid-url? normal-url)
    (let [short-url (generate-short-url)]
      (db/create-url! short-url normal-url)
      (make-response 201 short-url))
    (make-response 400 "Ошибка")))

;; Получение обычной ссылки
(defn- get-url [short-url]
  (if-let [record (db/find-url short-url)]
    (make-response 200 (:normal_url record))
    (make-response 404 "Ошибка")))

;; Изменение ссылки
(defn- edit-url [short-url normal-url]
  (if (db/find-url short-url)
    (if (valid-url? normal-url)
      (do
        (db/update-url! short-url normal-url)
        (make-response 200 "OK"))
      (make-response 400 "Ошибка"))
    (make-response 404 "Ошибка")))

;; Удаление ссылки
(defn- remove-url [short-url]
  (if (db/find-url short-url)
    (do
      (db/delete-url! short-url)
      (make-response 200 "OK"))
    (make-response 404 "Ошибка")))

;; Главный обработчик HTTP-запросов
(defn app [request]
  (let [method (:request-method request)
        uri (or (:uri request) "/")
        path (if (str/starts-with? uri "/")
               (subs uri 1)
               uri)
        slash-index (.indexOf ^String path "/")]

    (cond

      ;; POST /normal-url
      (= method :post)
      (if (and (not (str/blank? path))
               (= slash-index -1))
        (if-let [normal-url (decode-path-segment path)]
          (create-url normal-url)
          (make-response 400 "Ошибка"))
        (make-response 400 "Ошибка"))

      ;; GET /short-url
      (= method :get)
      (if (and (not (str/blank? path))
               (= slash-index -1))
        (get-url path)
        (make-response 400 "Ошибка"))

      ;; PUT /short-url/normal-url
      (= method :put)
      (if (pos? slash-index)
        (let [short-url (subs path 0 slash-index)
              encoded-normal-url (subs path (inc slash-index))]
          (if-let [normal-url (decode-path-segment encoded-normal-url)]
            (edit-url short-url normal-url)
            (make-response 400 "Ошибка")))
        (make-response 400 "Ошибка"))

      ;; DELETE /short-url
      (= method :delete)
      (if (and (not (str/blank? path))
               (= slash-index -1))
        (remove-url path)
        (make-response 400 "Ошибка"))

      :else
      (make-response 404 "Ошибка"))))

;; Настройка Jetty для обработки URL с закодированными слешами
(defn- configure-uri-compliance [server]
  (doseq [connector (.getConnectors server)]
    (when-let [http-factory
               (.getConnectionFactory connector HttpConnectionFactory)]
      (.setUriCompliance
        (.getHttpConfiguration http-factory)
        (UriCompliance/from "RFC3986,AMBIGUOUS_PATH_SEPARATOR")))))

;; Запуск сервера
(defn start-server [port]
  (db/init-db!)
  (println (str "URL Shortener server started on port " port))
  (run-jetty app
             {:port port
              :join? true
              :configurator configure-uri-compliance}))
