(defproject url-shortener "0.1.0"
  :description "REST API URL Shortener"

:dependencies
[[org.clojure/clojure "1.10.3"]
 [ring/ring-jetty-adapter "1.15.6"]
 [korma "0.4.3"]
 [org.xerial/sqlite-jdbc "3.54.1.0"]
 [org.slf4j/slf4j-simple "2.0.17"]]

  :source-paths ["src"]
  :resource-paths ["resources"]

  :main url-shortener.core

  :uberjar-name "url-shortener-0.1.0-standalone.jar"

  :profiles
  {:uberjar
   {:aot [url-shortener.core]}})