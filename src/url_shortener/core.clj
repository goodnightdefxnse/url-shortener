
(ns url-shortener.core
  (:require [url-shortener.server :as server]
            [url-shortener.cli :as cli])
  (:gen-class))

;; Настройка UTF-8 для вывода текста в консоль
(defn- run-with-utf8-output [f]
  (let [writer
        (java.io.PrintWriter.
          (java.io.OutputStreamWriter.
            (java.io.FileOutputStream.
              java.io.FileDescriptor/out)
            java.nio.charset.StandardCharsets/UTF_8)
          true)]
    (binding [*out* writer]
      (f))))

;; Главная точка входа приложения
(defn -main [& args]
  (run-with-utf8-output
    (fn []
      (if-let [port-arg (first args)]
        (let [port (try
                     (Integer/parseInt port-arg)
                     (catch NumberFormatException _ nil))]
          (if (and port (<= 1 port 65535))
            (server/start-server port)
            (do
              (println "Ошибка: укажите правильный порт от 1 до 65535.")
              (System/exit 1))))
        (cli/run-cli)))))
