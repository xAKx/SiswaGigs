<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<% response.setHeader("Cache-Control", "no-store"); %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <title>SiswaGigs | Campus gigs for UiTM students</title>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <link rel="stylesheet" href="assets/css/style.css">
        <link rel="stylesheet" href="assets/css/home.css">
        <script src="assets/js/home-carousel.js" defer></script>
    </head>
    <body class="home-page">
        <a class="skip" href="#main">Skip to main content</a>
        <%@ include file="/WEB-INF/views/shared/site-header.jspf" %>
        <main id="main" class="home-main">
            <section class="home-hero" aria-labelledby="home-title">
                <div class="home-intro">
                    <h1 id="home-title">Find your next <span>campus gig.</span></h1>
                    <p class="home-lead">Find short jobs with other UiTM students, or post a gig when you need a hand.</p>
                    <div class="row home-actions">
                        <a class="btn" href="gigs">Browse gigs</a>
                        <account:choose>
                            <account:when test="${empty headerAccountUser}">
                                <a class="btn alt" href="register">Create an account</a>
                            </account:when>
                            <account:when test="${not headerAdmin}">
                                <a class="btn alt" href="gigs/create">Post a gig</a>
                            </account:when>
                        </account:choose>
                    </div>
                    <account:if test="${empty headerAccountUser}">
                        <p class="home-signin">Already registered? <a href="login">Log in</a></p>
                    </account:if>
                </div>

                <section class="home-carousel" aria-labelledby="example-gigs" data-home-carousel>
                    <h2 id="example-gigs" class="home-visually-hidden">Example gigs</h2>
                    <div id="gig-photos">
                        <figure class="home-slide" data-carousel-slide>
                            <img src="assets/images/home/poster-design.webp" width="1200" height="800"
                                 fetchpriority="high" alt="Students reviewing a printed poster around a design studio table">
                            <figcaption>
                                <span>Example gig</span>
                                <h3>Design an event poster</h3>
                            </figcaption>
                        </figure>
                        <figure class="home-slide" data-carousel-slide hidden>
                            <img src="assets/images/home/peer-tutoring.webp" width="1200" height="800"
                                 loading="lazy" alt="Two students working through notes together in a library">
                            <figcaption>
                                <span>Example gig</span>
                                <h3>Tutor a classmate</h3>
                            </figcaption>
                        </figure>
                        <figure class="home-slide" data-carousel-slide hidden>
                            <img src="assets/images/home/video-editing.webp" width="1200" height="800"
                                 loading="lazy" alt="Students editing a video on a laptop beside a camera">
                            <figcaption>
                                <span>Example gig</span>
                                <h3>Edit a short video</h3>
                            </figcaption>
                        </figure>
                    </div>
                    <div class="home-carousel-controls" role="group" aria-label="Carousel controls" data-carousel-controls hidden>
                        <button type="button" aria-label="Previous example" aria-controls="gig-photos" data-carousel-previous>
                            <span class="home-chevron home-chevron-previous" aria-hidden="true"></span>
                        </button>
                        <span class="home-carousel-position" aria-hidden="true" data-carousel-position>1 / 3</span>
                        <button type="button" aria-label="Next example" aria-controls="gig-photos" data-carousel-next>
                            <span class="home-chevron" aria-hidden="true"></span>
                        </button>
                    </div>
                    <p class="home-visually-hidden" role="status" data-carousel-status></p>
                </section>
            </section>

            <section class="home-categories" aria-labelledby="home-categories-title">
                <h2 id="home-categories-title">Browse by category</h2>
                <ul class="home-category-list">
                    <li>
                        <a href="gigs?category=Design">
                            <strong>Design</strong>
                            <span>Posters and graphics for campus events.</span>
                        </a>
                    </li>
                    <li>
                        <a href="gigs?category=Tutoring">
                            <strong>Tutoring</strong>
                            <span>Revision sessions and help with coursework.</span>
                        </a>
                    </li>
                    <li>
                        <a href="gigs?category=Video%20Editing">
                            <strong>Video editing</strong>
                            <span>Short clips, highlights and event recaps.</span>
                        </a>
                    </li>
                </ul>
            </section>

            <section class="home-guide" aria-labelledby="home-guide-title">
                <h2 id="home-guide-title">How it works</h2>
                <div class="home-guide-options">
                    <div>
                        <h3>Find work</h3>
                        <p>Browse gigs and apply with your UiTM account. Check <strong>My applications</strong> for the poster’s decision.</p>
                    </div>
                    <div>
                        <h3>Get help</h3>
                        <p>Post what you need, the hourly rate and the deadline. Review applications for your gig in <strong>My jobs</strong>.</p>
                    </div>
                </div>
            </section>
        </main>
        <footer class="foot home-footer">SiswaGigs &middot; Student gig marketplace for UiTM</footer>
    </body>
</html>
