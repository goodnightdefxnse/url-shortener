
(ns url-shortener.db
  (:refer-clojure :exclude [update])
  (:require [korma.db :refer [defdb sqlite3]]
            [korma.core :refer [defentity table exec-raw
                                insert values select where
                                update set-fields delete]]))

;; Подключение к SQLite
(defdb db
  (sqlite3 {:db "url_shortener.db"}))

;; Описание таблицы
(defentity urls
  (table :urls))

;; Создание таблицы при запуске приложения
(defn init-db! []
  (exec-raw
    "CREATE TABLE IF NOT EXISTS urls (
       short_url TEXT PRIMARY KEY,
       normal_url TEXT NOT NULL
     )"))

;; Добавление новой пары URL
(defn create-url! [short-url normal-url]
  (insert urls
    (values {:short_url short-url
             :normal_url normal-url})))

;; Поиск обычного URL по короткому
(defn find-url [short-url]
  (first
    (select urls
      (where {:short_url short-url}))))

;; Изменение обычного URL
(defn update-url! [short-url normal-url]
  (update urls
    (set-fields {:normal_url normal-url})
    (where {:short_url short-url})))

;; Удаление короткого URL
(defn delete-url! [short-url]
  (delete urls
    (where {:short_url short-url})))
