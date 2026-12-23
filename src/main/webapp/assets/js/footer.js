class FooterContent extends HTMLElement{
    connectedCallback(){
        this.innerHTML = `<div class="footer-top-wrap">
        <div class="container">
            <div class="footer-widgets-wrap">
                <div class="row">
                    <div class="col-lg-4 col-md-7">
                        <div class="footer-widget">
                            <div class="footer-about">
                                <div class="footer-logo logo">
                                    <a href="index.html"><img src="assets/img/logo/white_logo.png" alt="Logo"></a>
                                </div>
                                <div class="footer-text">
                                    <p>Making beauty especially relating complot especial common questions tend to recur
                                        through posts or queries standards vary orem donor command tei.</p>
                                </div>
                                <div class="footer-social">
                                    <a href="#"><i class="fab fa-facebook-f"></i></a>
                                    <a href="#"><i class="fab fa-twitter"></i></a>
                                    <a href="#"><i class="fab fa-pinterest-p"></i></a>
                                    <a href="#"><i class="fab fa-linkedin-in"></i></a>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="col-lg-3 col-md-5 col-sm-6">
                        <div class="footer-widget">
                            <h4 class="fw-title">About Us</h4>
                            <ul class="list-wrap">
                                <li><a href="#">About Company</a></li>
                                <li><a href="#">Affiliate Program</a></li>
                                <li><a href="#">Customer Spotlight</a></li>
                                <li><a href="#">Reseller Program</a></li>
                                <li><a href="shop.html">Our Shop</a></li>
                                <li><a href="#">Price & Plans</a></li>
                            </ul>
                        </div>
                    </div>
                    <div class="col-lg-2 col-md-5 col-sm-6">
                        <div class="footer-widget">
                            <h4 class="fw-title">Support</h4>
                            <ul class="list-wrap">
                                <li><a href="#">Knowledge Base</a></li>
                                <li><a href="blog.html">Blog</a></li>
                                <li><a href="#">Developer API</a></li>
                                <li><a href="#">FAQ</a></li>
                                <li><a href="#">Team</a></li>
                                <li><a href="contact.html">Contact</a></li>
                            </ul>
                        </div>
                    </div>
                    <div class="col-lg-3 col-md-5">
                        <div class="footer-widget">
                            <h4 class="fw-title">CONTACT US</h4>
                            <div class="footer-contact-wrap">
                                <p>4140 Parker Rd. Allentown, New Mexico 31134</p>
                                <ul class="list-wrap">
                                    <li class="phone"><i class="fas fa-phone"></i> +1 31-6555-0116</li>
                                    <li class="mail"><i class="fas fa-envelope"></i> Suxnix@example.com</li>
                                    <li class="website"><i class="fas fa-globe"></i> www.suxnixdomain.com</li>
                                </ul>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        <div class="footer-shape one">
            <img src="assets/img/others/footer_shape01.png" alt="img" class="wow fadeInLeft" data-wow-delay=".3s"
                 data-wow-duration="1s">
        </div>
        <div class="footer-shape two">
            <img src="assets/img/others/footer_shape02.png" alt="img" class="wow fadeInRight" data-wow-delay=".3s"
                 data-wow-duration="1s">
        </div>
    </div>
    <div class="copyright-wrap">
        <div class="container">
            <div class="row align-items-center">
                <div class="col-md-7">
                    <div class="copyright-text">
                        <p>Copyright © 2024 Suxnix All Rights Reserved.</p>
                    </div>
                </div>
                <div class="col-md-5">
                    <div class="payment-card text-center text-md-end">
                        <img src="assets/img/others/card_img.png" alt="card">
                    </div>
                </div>
            </div>
        </div>
    </div>`
    }
}
customElements.define("footer-content", FooterContent);