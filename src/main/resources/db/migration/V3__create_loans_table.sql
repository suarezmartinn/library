CREATE TABLE IF NOT EXISTS loans (
	id BIGSERIAL PRIMARY KEY NOT NULL,
	loan_date DATE NOT NULL,
	expected_return_date DATE NOT NULL,
	actual_return_date DATE,
	status VARCHAR(20) NOT NULL,
	member_id BIGINT NOT NULL,
	book_id BIGINT NOT NULL,
	CONSTRAINT fk_member
		FOREIGN KEY(member_id)
			REFERENCES members(id),
	CONSTRAINT fk_book
		FOREIGN KEY(book_id)
			REFERENCES books(id)
);