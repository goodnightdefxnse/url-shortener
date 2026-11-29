
(ns url-shortener.cli
  (:require [url-shortener.client :as client]
            [clojure.string :as str]))

;; Ввод данных пользователя
(defn- ask-input [message]
  (println message)
  (print "  > ")
  (flush)
  (read-line))

;; Отправка запроса и вывод ответа
(defn- show-response [request expected-status show-body?]
  (try
    (let [response (request)]
      (if (= (:status response) expected-status)
        (println (str "Ответ: "
                      (if show-body?
                        (:body response)
                        "OK")))
        (println "Ответ: Ошибка")))
    (catch Exception _
      (println "Ответ: Ошибка"))))

;; Создание короткой ссылки
(defn- create-action []
  (let [normal-url (ask-input
                     "Введите обычный URL для сокращения:")]
    (if (str/blank? normal-url)
      (println "Ответ: Ошибка")
      (show-response
        #(client/create-url (str/trim normal-url))
        201
        true))))

;; Получение обычной ссылки
(defn- show-action []
  (let [short-url (ask-input
                    "Введите короткий URL:")]
    (if (str/blank? short-url)
      (println "Ответ: Ошибка")
      (show-response
        #(client/get-url (str/trim short-url))
        200
        true))))

;; Изменение ссылки
(defn- update-action []
  (let [input (ask-input
                "Введите короткий URL и новый обычный URL через пробел:")]
    (let [parts (str/split (str/trim (or input "")) #"\s+" 2)]
      (if (= (count parts) 2)
        (show-response
          #(client/update-url (first parts) (second parts))
          200
          false)
        (println "Ответ: Ошибка")))))

;; Удаление ссылки
(defn- delete-action []
  (let [short-url (ask-input
                    "Введите короткий URL для удаления:")]
    (if (str/blank? short-url)
      (println "Ответ: Ошибка")
      (show-response
        #(client/delete-url (str/trim short-url))
        200
        false))))

;; Главное меню программы
(defn run-cli []
  (println "Клиент URL Shortener")

  (loop []
    (println "\n=== URL Shortener ===")
    (println "1. Создать")
    (println "2. Показать")
    (println "3. Изменить")
    (println "4. Удалить")
    (println "5. Выйти")
    (print "Выберите действие: ")
    (flush)

    (let [choice (read-line)]
      (cond
        (= choice "1")
        (do
          (create-action)
          (recur))

        (= choice "2")
        (do
          (show-action)
          (recur))

        (= choice "3")
        (do
          (update-action)
          (recur))

        (= choice "4")
        (do
          (delete-action)
          (recur))

        (= choice "5")
        (println "До свидания!")

        (nil? choice)
        (println "\nЗавершение программы.")

        :else
        (do
          (println "Неверный выбор. Попробуйте снова.")
          (recur))))))
