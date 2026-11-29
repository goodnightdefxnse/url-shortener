(ns url-shortener.client
  (:require [clojure.string :as str])
  (:import [java.net URI URLEncoder]
           [java.net.http HttpClient
            HttpRequest
            HttpRequest$BodyPublishers
            HttpResponse$BodyHandlers]))

(def base-url "http://localhost:8080")

(def http-client (HttpClient/newHttpClient))

;; Кодирование URL для передачи в одном сегменте пути
(defn- encode-path-segment [value]
  (-> (URLEncoder/encode value "UTF-8")
      (str/replace "+" "%20")))

(defn- send-request [method path body]
  (let [publisher (if (nil? body)
                    (HttpRequest$BodyPublishers/noBody)
                    (HttpRequest$BodyPublishers/ofString body))
        request (-> (HttpRequest/newBuilder
                      (URI/create (str base-url path)))
                    (.header "Content-Type" "text/plain; charset=utf-8")
                    (.method method publisher)
                    (.build))
        response (.send http-client request
                        (HttpResponse$BodyHandlers/ofString))]
    {:status (.statusCode response)
     :body (.body response)}))

;; Создание короткой ссылки
(defn create-url [normal-url]
  (send-request "POST"
                (str "/" (encode-path-segment normal-url))
                nil))

;; Получение обычной ссылки
(defn get-url [short-url]
  (send-request "GET" (str "/" short-url) nil))

;; Изменение обычной ссылки
(defn update-url [short-url normal-url]
  (send-request "PUT"
                (str "/" short-url "/" (encode-path-segment normal-url))
                nil))

;; Удаление короткой ссылки
(defn delete-url [short-url]
  (send-request "DELETE" (str "/" short-url) nil))
