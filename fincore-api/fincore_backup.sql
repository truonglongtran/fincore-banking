--
-- PostgreSQL database dump
--

\restrict 14oxzVZWMecHz77jVZAi8MzcNdAaMIzlaSC7s0ow4pZEiRwDZlXZRKHdKpcm6nz

-- Dumped from database version 16.16 (Ubuntu 16.16-0ubuntu0.24.04.1)
-- Dumped by pg_dump version 16.16 (Ubuntu 16.16-0ubuntu0.24.04.1)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: accounts; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.accounts (
    account_number character varying(20) NOT NULL,
    user_id bigint NOT NULL,
    account_type character varying(20) NOT NULL,
    balance numeric(19,2) DEFAULT 0.00 NOT NULL,
    interest_rate numeric(5,4) DEFAULT 0.0000 NOT NULL,
    is_locked boolean DEFAULT false NOT NULL,
    version integer DEFAULT 0 NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT accounts_balance_check CHECK ((balance >= (0)::numeric))
);


--
-- Name: audit_logs; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.audit_logs (
    log_id bigint NOT NULL,
    user_id bigint,
    action character varying(50) NOT NULL,
    target_id character varying(50),
    details text,
    ip_address character varying(45),
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);


--
-- Name: audit_logs_log_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.audit_logs_log_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: audit_logs_log_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.audit_logs_log_id_seq OWNED BY public.audit_logs.log_id;


--
-- Name: transactions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.transactions (
    transaction_id character varying(36) NOT NULL,
    from_account character varying(20),
    to_account character varying(20),
    amount numeric(19,2) NOT NULL,
    fee numeric(19,2) DEFAULT 0.00 NOT NULL,
    type character varying(20) NOT NULL,
    status character varying(20) NOT NULL,
    description character varying(255),
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT transactions_amount_check CHECK ((amount > (0)::numeric))
);


--
-- Name: users; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.users (
    user_id bigint NOT NULL,
    username character varying(50) NOT NULL,
    password_hash character varying(255) NOT NULL,
    full_name character varying(100) NOT NULL,
    email character varying(100) NOT NULL,
    role character varying(20) DEFAULT 'ROLE_CUSTOMER'::character varying NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);


--
-- Name: users_user_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.users_user_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: users_user_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.users_user_id_seq OWNED BY public.users.user_id;


--
-- Name: audit_logs log_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.audit_logs ALTER COLUMN log_id SET DEFAULT nextval('public.audit_logs_log_id_seq'::regclass);


--
-- Name: users user_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users ALTER COLUMN user_id SET DEFAULT nextval('public.users_user_id_seq'::regclass);


--
-- Data for Name: accounts; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.accounts (account_number, user_id, account_type, balance, interest_rate, is_locked, version, created_at) FROM stdin;
190555666	3	CHECKING	1500000.00	0.0000	f	0	2026-12-16 10:22:48.041746
190720163	5	CHECKING	1000000.00	0.0000	f	0	2026-12-16 22:48:13.849795
190111222	1	CHECKING	4272300.00	0.0000	f	8	2026-12-16 10:22:48.041746
190333444	2	CHECKING	10620000.00	0.0000	f	7	2026-12-16 10:22:48.041746
190111999	1	SAVINGS	20650557.30	0.0550	f	7	2026-12-16 10:22:48.041746
\.


--
-- Data for Name: audit_logs; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.audit_logs (log_id, user_id, action, target_id, details, ip_address, created_at) FROM stdin;
1	1	LOGIN	190111222	Dang nhap thanh cong tu ung dung Web	192.168.1.10	2026-12-16 10:22:48.064082
2	4	AUDIT_CHECK	SYSTEM	Kiem tra doi soat cuoi ngay	10.0.0.1	2026-12-16 10:22:48.064082
\.


--
-- Data for Name: transactions; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.transactions (transaction_id, from_account, to_account, amount, fee, type, status, description, created_at) FROM stdin;
TX-001	190111222	190333444	1000000.00	1100.00	TRANSFER	SUCCESS	Thanh toan tien nha	2026-12-10 08:30:00
TX-002	190333444	190111222	500000.00	1100.00	TRANSFER	SUCCESS	Hoan tien an trua	2026-12-11 12:15:00
TX-003	190111222	190555666	750000.00	1100.00	TRANSFER	SUCCESS	Chuyen khoan mua sach	2026-12-12 19:45:00
TX-004	190555666	190333444	2000000.00	1100.00	TRANSFER	FAILED	So du khong du	2026-12-13 09:00:00
TX-005	190333444	190555666	1200000.00	1100.00	TRANSFER	SUCCESS	Thuong du an	2026-12-14 16:20:00
IDEM-2026-9999	190111222	190333444	500000.00	1100.00	TRANSFER	SUCCESS	Test chuyen khoan Spring Boot	2026-12-16 22:01:20.704556
TX-CB954974	190111222	190333444	20000.00	1100.00	TRANSFER	SUCCESS	Test rate limit	2026-12-17 07:49:52.062565
TX-D7ED06B5	190111222	190333444	20000.00	1100.00	TRANSFER	SUCCESS	Test rate limit	2026-12-17 07:50:12.239877
TX-55918206	190111222	190333444	20000.00	1100.00	TRANSFER	SUCCESS	Test rate limit	2026-12-17 07:50:13.417609
TX-12514270	190111222	190333444	20000.00	1100.00	TRANSFER	SUCCESS	Test rate limit	2026-12-17 07:50:14.082799
TX-AD725971	190111222	190333444	20000.00	1100.00	TRANSFER	SUCCESS	Test rate limit	2026-12-17 07:50:14.561121
TX-AA960AFE	190111222	190333444	20000.00	1100.00	TRANSFER	SUCCESS	Test rate limit	2026-12-17 08:07:03.073527
\.


--
-- Data for Name: users; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.users (user_id, username, password_hash, full_name, email, role, created_at) FROM stdin;
2	tranthib	$2a$10$dummyhash2	Tran Thi B	thib@fincore.vn	ROLE_CUSTOMER	2026-12-16 10:22:48.030486
3	levanc	$2a$10$dummyhash3	Le Van C	vanc@fincore.vn	ROLE_CUSTOMER	2026-12-16 10:22:48.030486
4	admin	$2a$10$dummyadmin	System Admin	admin@fincore.vn	ROLE_ADMIN	2026-12-16 10:22:48.030486
1	nguyenvana	$2a$10$dummyhash1	Nguyen Van A	vana@fincore.vn	ROLE_CUSTOMER	2026-12-16 10:22:48.030486
5	hoangnam	$2a$10$JqPwcStzoYOYvfUlgDIRr.m.snGnjNZkflz1uEKjq5pT1Mek2w09O	Pham Hoang Nam	nam@fincore.vn	ROLE_CUSTOMER	2026-12-16 22:48:13.715116
\.


--
-- Name: audit_logs_log_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.audit_logs_log_id_seq', 2, true);


--
-- Name: users_user_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.users_user_id_seq', 5, true);


--
-- Name: accounts accounts_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.accounts
    ADD CONSTRAINT accounts_pkey PRIMARY KEY (account_number);


--
-- Name: audit_logs audit_logs_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.audit_logs
    ADD CONSTRAINT audit_logs_pkey PRIMARY KEY (log_id);


--
-- Name: transactions transactions_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.transactions
    ADD CONSTRAINT transactions_pkey PRIMARY KEY (transaction_id);


--
-- Name: users users_email_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_email_key UNIQUE (email);


--
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (user_id);


--
-- Name: users users_username_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_username_key UNIQUE (username);


--
-- Name: accounts accounts_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.accounts
    ADD CONSTRAINT accounts_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(user_id) ON DELETE RESTRICT;


--
-- Name: audit_logs audit_logs_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.audit_logs
    ADD CONSTRAINT audit_logs_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(user_id);


--
-- Name: transactions transactions_from_account_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.transactions
    ADD CONSTRAINT transactions_from_account_fkey FOREIGN KEY (from_account) REFERENCES public.accounts(account_number);


--
-- Name: transactions transactions_to_account_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.transactions
    ADD CONSTRAINT transactions_to_account_fkey FOREIGN KEY (to_account) REFERENCES public.accounts(account_number);


--
-- PostgreSQL database dump complete
--

\unrestrict 14oxzVZWMecHz77jVZAi8MzcNdAaMIzlaSC7s0ow4pZEiRwDZlXZRKHdKpcm6nz

