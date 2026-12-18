-- Script original de dados iniciais (entregue com o projeto).
-- Melhoria pós-avaliação: deixou de ser obrigatório, porque a aplicação cria
-- os papéis ADMIN/USER e o administrador de demonstração ao arrancar
-- (ver DataInitializer). Passou a usar INSERT IGNORE, para poder ser corrido
-- mesmo depois disso sem dar erro de chave duplicada.
INSERT IGNORE INTO filmotokio.roles (id,name) VALUES ('1', 'ADMIN');
INSERT IGNORE INTO filmotokio.roles (id,name) VALUES ('2', 'USER');
--username/password tokioschool/tokioschool
INSERT IGNORE INTO filmotokio.users (id,active,password,email,username)VALUES(1,1,'$2a$10$FyBRfoOl8RIYq71/dqFIOuqmyJe3aygjaP/ocsLJEzsFFjHFe1J1W','tokioschool@tokioschool.com','tokioschool');
INSERT IGNORE INTO filmotokio.users_roles(user_id,role_id)values(1,1);