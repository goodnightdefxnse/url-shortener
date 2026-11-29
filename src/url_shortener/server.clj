
(ns url-shortener.server
  (:require [ring.adapter.jetty :refer [run-jetty]]
            [clojure.string :as str]
            [url-shortener.db :as db]))

(defn- make-response [status body]
  {:status status
   :headers {"Content-Type" "text/plain; charset=utf-8"}
   :body body})

(defn- read-request-body [request]
  (some-> (:body request) slurp str/trim))

(defn- valid-url? [url]
  (and (string? url)
       (not (str/blank? url))
       (or (str/starts-with? (str/lower-case url) "http://")
           (str/starts-with? (str/lower-case url) "https://"))))

(defn- generate-short-url []
  (loop []
    (let [short-url
          (subs (str (java.util.UUID/randomUUID)) 0 8)]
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
        uri (:uri request)
        path (subs uri 1)
        slash-index (.indexOf ^String path "/")
        query (when-let [q (:query-string request)]
                (str "?" q))]
    (cond

      ;; POST /normal-url
      (and (= method :post)
           (not (str/blank? path)))
      (if (= path "shorten")
        (create-url (read-request-body request))
        (create-url (str path query)))

      ;; GET /short-url
      (and (= method :get)
           (not (str/blank? path))
           (= slash-index -1))
      (get-url path)

      ;; PUT /short-url /normal-url
      (and (= method :put)
           (not (str/blank? path)))
      (if (pos? slash-index)
        (edit-url
          (subs path 0 slash-index)
          (str (subs path (inc slash-index)) query))
        (edit-url path (read-request-body request)))

      ;; DELETE /short-url
      (and (= method :delete)
           (not (str/blank? path))
           (= slash-index -1))
      (remove-url path)

      :else
      (make-response 404 "Ошибка"))))

(defn start-server [port]
  (db/init-db!)
  (println (str "URL Shortener server started on port " port))
  (run-jetty app {:port port :join? true}))
