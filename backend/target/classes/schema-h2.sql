CREATE TABLE sys_user (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(100) NOT NULL,
  password VARCHAR(255) NOT NULL,
  email VARCHAR(255),
  nickname VARCHAR(100),
  avatar_url VARCHAR(255),
  role VARCHAR(50),
  status BOOLEAN,
  create_time TIMESTAMP,
  update_time TIMESTAMP
);

CREATE TABLE post (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(255) NOT NULL,
  summary VARCHAR(1024),
  content CLOB,
  cover_url VARCHAR(255),
  category_id BIGINT,
  author_id BIGINT,
  view_count INT DEFAULT 0,
  like_count INT DEFAULT 0,
  comment_count INT DEFAULT 0,
  published BOOLEAN DEFAULT FALSE,
  create_time TIMESTAMP,
  update_time TIMESTAMP
);
CREATE TABLE category (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  description VARCHAR(1024),
  sort INT DEFAULT 0,
  create_time TIMESTAMP,
  update_time TIMESTAMP
);

-- insert sample category and post
INSERT INTO category (name, description, sort, create_time, update_time) VALUES ('默认分类','自动创建的默认分类',0,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP);
INSERT INTO post (title, summary, content, cover_url, category_id, author_id, view_count, like_count, comment_count, published, create_time, update_time)
VALUES ('示例文章','这是一个示例摘要','示例正文内容',NULL,1,1,0,0,0,TRUE,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP);

CREATE TABLE tag (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  create_time TIMESTAMP,
  update_time TIMESTAMP
);

CREATE TABLE post_tag (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  post_id BIGINT,
  tag_id BIGINT
);

CREATE TABLE post_like (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  post_id BIGINT,
  user_id BIGINT,
  create_time TIMESTAMP
);

CREATE TABLE comment (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  post_id BIGINT,
  user_id BIGINT,
  content VARCHAR(2000),
  create_time TIMESTAMP
);
