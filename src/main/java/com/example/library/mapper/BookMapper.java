package com.example.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.library.entity.Book;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface BookMapper extends BaseMapper<Book> {

    /** 乐观扣库存：仅当 stock > 0 时更新，体现 SQL 与事务配合 */
    @Update("UPDATE book SET stock = stock - 1, borrow_count = borrow_count + 1 WHERE id = #{bookId} AND stock > 0")
    int decreaseStock(@Param("bookId") Long bookId);
}
