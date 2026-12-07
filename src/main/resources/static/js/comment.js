function toggleReplyWriter(target) {
	const commentItem = $(target).closest(".comment_item");
	const commentWriter = commentItem.children().children().children(".comment_writer");
	if (commentWriter.hasClass("hidden")) {
		commentWriter.removeClass("hidden");
	} else {
		commentWriter.addClass("hidden");
	}
}

function loadComment(page) {
    const category = $('#category').text();
    const postId = $('#post_id').text();
	const url = "/community/board/"+ category + "/" + postId +"/comment/list?page=" + page;
	const commentBox = $(".comment_box");
	commentBox.load(url);	
}

function loadReply(target) {
	const url = $(target).attr("url") + "?page=1";
	const replyList = $(target).closest(".comment_item").children().children().children(".comment_reply_list");

	if ($(target).is("[first]")) {
		$(target).removeAttr("first")
		replyList.load(url);
	} else {
		if (replyList.hasClass("hidden")) {
			replyList.removeClass("hidden");
		} else {
			replyList.addClass("hidden");
		}
	}
}

function loadNextReply(target, page) {
    const url = $(target).attr("url") + "?page=" + page;
    const replyList = $(target).parent();
    $(target).remove();
    $.ajax({
        type : 'get',
        url : url,
        dataType : 'html',
        success : function(data) {
            replyList.append(data);
        }
    });
}

function processError(response, category, postId) {
	const message = response.responseText.trim();
	const status = response.status;

	if (status == 401) {
		alert(message);
		location.href= "/community/members/login?redirectURL=/board/" + category + "/" + postId;
	} else {
		$("body").html(message);
	}
}

function addComment(target, parentId) {
	const category = $("#category").text();
	const postId = $("#post_id").text();
	const content = $(target).parent().parent().children(".comment_input_area").val();
	const url = "/community/board/"+ category + "/" + postId +"/comment/create";

	const commentBox = $(".comment_box");
	$.ajax({
		type : 'post',
		url : url,
		data : {"content" : content, "parentId" : parentId},
		dataType : 'html',
		success : function(data) {
		    if (parentId == 0) {
		        const commentPage = 1;
		        loadComment(commentPage);
		    } else {
		        $(target).closest(".comment_writer").addClass("hidden");
		        const replyList = $(target).closest(".comment_item").find(".comment_reply_list");
		        replyList.append(data);
		    }

		    const total = $(".comment_header").children();
            total.text(Number(total.text()) + 1);
		}, error : function(response) {
			processError(response, category, postId);
		}
	});
}

function addReplyComment(target) {
	const category = $('#category').text();
	const postId = $('#post_id').text();
	const content = $(target).parent().parent().children(".comment_input_area").val();
	const commentItem = $(target).closest(".comment_item");
	const commentId = commentItem.attr("id");
	const url = "/community/board/"+ category + "/" + postId +"/comment/reply/" + commentId;
	$.ajax({
		type : 'post',
		url : url,
		data: {"content" : content},
		dataType: 'html',
		success : function(data) {
			const replyCommentList = commentItem.children().children().children(".comment_reply_list");
			replyCommentList.append(data);
			$(target).closest(".comment_writer").addClass("hidden");
			const total = $(".comment_header").children();
			total.text(Number(total.text()) + 1);
		}, error : function(response) {
			processError(response, category, postId);
		}
	});
}

function switchCommentToEditor(target) {
	const content = $(target).closest(".comment").children(".comment_content").text();

	const commentItem = $(target).closest(".comment_item");
	const commentEditor = getEditorFromCommentItem(commentItem);
	const textarea = commentEditor.children(".comment_input_area");	
	textarea.val(content);

	const comment = $(target).closest(".comment");
	comment.addClass("hidden");
	commentEditor.removeClass("hidden");
}

function cancelEditComment(target) {
	const commentItem = $(target).closest(".comment_item");
	const commentEditor = getEditorFromCommentItem(commentItem);
	const comment = getCommentFromCommentItem(commentItem);
	comment.removeClass("hidden");
	commentEditor.addClass("hidden");
}

function editComment(target) {
	const category = $('#category').text();
	const postId = $('#post_id').text();
	const commentItem = $(target).closest(".comment_item");
	const commentId = commentItem.attr("id");

	const commentEditor = getEditorFromCommentItem(commentItem);
	const textarea = commentEditor.children(".comment_input_area");
	const content = textarea.val(); 

	const comment = getCommentFromCommentItem(commentItem);
	const url = "/community/board/"+ category + "/" + postId +"/comment/update/" + commentId;

	$.ajax({
		type : 'post',
		url : url,
		data: {"content" : content},
		dataType: 'html',
		success : function(data) {
			comment.replaceWith(data);
			comment.removeClass("hidden");
			commentEditor.addClass("hidden");
		},
		error:function(response) {
			processError(response, category, postId);
		}
	});
}

function deleteComment(target) {
	const category = $('#category').text();
	const postId = $('#post_id').text();
	const commentItem = $(target).closest(".comment_item");
	const commentId = commentItem.attr("id");
	const url = "/community/board/"+ category + "/" + postId +"/comment/delete/" + commentId;

	$.ajax({
		type : 'post',
		url : url,
		success : function() {
			const commentWrap = commentItem.children().children(".comment_wrap");
			const comment = commentWrap.children(".comment");
			comment.html('<div class="comment_content">삭제된 댓글입니다</div');

			commentWrap.remove(".comment_editor");
			commentWrap.remove(".comment_writer");
		}, error:function(response) {
			processError(response, category, postId);
		}
	});
}

function getEditorFromCommentItem(commentItem) {
	return commentItem.children().children().children(".comment_editor");
}

function getCommentFromCommentItem(commentItem) {
	return comment = commentItem.children().children().children(".comment");
}

function like(button) {
    const category = $('#category').text();
    const postId = $('#post_id').text();
    const commentItem = $(button).closest(".comment_item");
    const commentId = commentItem.attr("id");

    const url = "/community/board/"+ category + "/" + postId +"/comment/likes";

    $.ajax({
        type : 'post',
        url : url,
        dataType : 'text',
        data: {"commentId" : commentId},
        success : function(data) {
            const count = $(button).next();
            count.text(data);
        }, error : function(response) {
            processError(response, category, postId);
        }
    });
}

function dislike(button) {
	const category = $('#category').text();
	const postId = $('#post_id').text();
	const commentItem = $(button).closest(".comment_item");
	const commentId = commentItem.attr("id");

	const url = "/community/board/"+ category + "/" + postId +"/comment/dislike";

	$.ajax({
		type : 'post',
		url : url,
		dataType : 'text',
		data: {"commentId" : commentId},
		success : function(data) {
			const count = $(button).next();
			count.text(data);
		}, error : function(response) {
            processError(response, category, postId);
        }
	});
}

// likes와 dislike를 하나의 reaction으로 처리하는 경우
//function count(button, column) {
//	const category = $('#category').text();
//	const postId = $('#post_id').text();
//	const commentItem = $(button).closest(".comment_item");
//	const commentId = commentItem.attr("id");
//
//	const url = "/community/board/"+ category + "/" + postId +"/comment/count";
//
//	$.ajax({
//		type : 'post',
//		url : url,
//		dataType : 'text',
//		data: {"column" : column, "commentId" : commentId},
//		success : function(data) {
//			const count = $(button).next();
//			count.text(data);
//		}
//	});
//}

$(window).on('load', function() {
    const commentPage = 1;
	loadComment(commentPage);
})
