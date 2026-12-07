package com.board.repository;

import java.util.List;
import java.util.Map;

import com.board.controller.comment.CommentForm;
import com.board.entity.Comment;
import com.board.entity.Member;
import com.board.entity.Post;
import com.board.repository.jpa.comment.CommentDTO;
import com.board.repository.jpa.comment.SliceResult;

public interface CommentRepository {
	Long insertComment(Member member, CommentForm commentForm);
	Comment findOne(Long commentId);
	List<Long> findAllParentIdsToRoot(Long commentId);
	List<CommentDTO> findComments(Long postId, int page);
	SliceResult findReplyCommentsAndHasNext(Long postId, Long parentId, int page);
	Map<Long, Integer> findCounts(List<Post> postList, String category);
	Long findTotalCommentCount(Long postId);
	Long findRootCommentCount(Long postId);
	int findCount(String category, String column, Long commentId);
	int updateCount(String category, String column, Long commentId);
	int updateContent(String category, Long commentId, String content);
	void incrementReplyCountAllParent(List<Long> parentIds);
	int deleteComment(String category, Long commentId);
}
